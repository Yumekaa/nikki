package app.lifelog.nikki.presentation.summary

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.MetricType
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryMetric
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.SummaryMetricRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.repository.SummarySectionRepository
import app.lifelog.nikki.domain.usecase.GenerateDailySummariesWithTagsUseCase
import app.lifelog.nikki.domain.usecase.GenerateMonthlySummaryUseCase
import app.lifelog.nikki.domain.usecase.GenerateWeeklySummaryUseCase
import java.text.DecimalFormat
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SummaryListViewModel(
    private val summaryRepository: SummaryRepository,
    private val summaryMetricRepository: SummaryMetricRepository,
    private val summarySectionRepository: SummarySectionRepository,
    private val generateDailySummariesWithTagsUseCase: GenerateDailySummariesWithTagsUseCase,
    private val generateWeeklySummaryUseCase: GenerateWeeklySummaryUseCase,
    private val generateMonthlySummaryUseCase: GenerateMonthlySummaryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SummaryListUiState())
    val uiState: StateFlow<SummaryListUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                summaryRepository.observeSummariesByType(SummaryType.DAILY),
                summaryRepository.observeSummariesByType(SummaryType.WEEKLY),
                summaryRepository.observeSummariesByType(SummaryType.MONTHLY)
            ) { daily, weekly, monthly ->
                (daily + weekly + monthly).sortedWith(
                    compareByDescending<Summary> { it.periodEndLogDate }
                        .thenByDescending { it.generatedAt }
                )
            }.collect { summaries ->
                _uiState.update { state ->
                    val items = summaries.map { it.toSummaryListItemUi() }
                    state.copy(
                        items = items,
                        selectedItem = state.selectedItem?.let { selected ->
                            items.firstOrNull { it.id == selected.id }
                        }
                    )
                }
            }
        }
    }

    fun onGenerateDailySummariesClick() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    summaryGeneration = SummaryGenerationUiState(
                        isGenerating = true,
                        message = "タグと日次サマリー生成中..."
                    )
                )
            }

            runCatching {
                generateDailySummariesWithTagsUseCase.generateRecentMissingSummariesWithTags()
            }.fold(
                onSuccess = { result ->
                    _uiState.update { state ->
                        state.copy(
                            summaryGeneration = SummaryGenerationUiState(
                                message = if (result.generatedSummaryCount == 0) {
                                    "生成対象の日次サマリーはありません"
                                } else {
                                    "タグ${result.generatedTagCount}件、日次サマリー${result.generatedSummaryCount}件を生成しました"
                                }
                            )
                        )
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "Daily summary generation failed.", error)
                    _uiState.update { state ->
                        state.copy(
                            summaryGeneration = SummaryGenerationUiState(
                                message = "タグまたは日次サマリー生成に失敗しました",
                                isError = true
                            )
                        )
                    }
                }
            )
        }
    }

    fun onGenerateWeeklySummaryClick() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    summaryGeneration = SummaryGenerationUiState(
                        isGenerating = true,
                        message = "週次サマリー生成中..."
                    )
                )
            }

            runCatching {
                generateWeeklySummaryUseCase.generateRecentMissingWeeks()
            }.fold(
                onSuccess = { summaries ->
                    _uiState.update { state ->
                        state.copy(
                            summaryGeneration = SummaryGenerationUiState(
                                message = if (summaries.isEmpty()) {
                                    "生成対象の週次サマリーはありません"
                                } else {
                                    "週次サマリー${summaries.size}件を生成しました"
                                }
                            )
                        )
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "Weekly summary generation failed.", error)
                    _uiState.update { state ->
                        state.copy(
                            summaryGeneration = SummaryGenerationUiState(
                                message = "週次サマリー生成に失敗しました",
                                isError = true
                            )
                        )
                    }
                }
            )
        }
    }

    fun onGenerateMonthlySummaryClick() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    summaryGeneration = SummaryGenerationUiState(
                        isGenerating = true,
                        message = "月次サマリー生成中..."
                    )
                )
            }

            runCatching {
                generateMonthlySummaryUseCase.generateRecentMissingMonths()
            }.fold(
                onSuccess = { summaries ->
                    _uiState.update { state ->
                        state.copy(
                            summaryGeneration = SummaryGenerationUiState(
                                message = if (summaries.isEmpty()) {
                                    "生成対象の月次サマリーはありません"
                                } else {
                                    "月次サマリー${summaries.size}件を生成しました"
                                }
                            )
                        )
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "Monthly summary generation failed.", error)
                    _uiState.update { state ->
                        state.copy(
                            summaryGeneration = SummaryGenerationUiState(
                                message = "月次サマリー生成に失敗しました",
                                isError = true
                            )
                        )
                    }
                }
            )
        }
    }

    fun onSummarySelected(summaryId: String) {
        _uiState.update { state ->
            state.copy(
                selectedItem = state.items.firstOrNull { it.id == summaryId }
            )
        }
        viewModelScope.launch {
            val metrics = summaryMetricRepository.getMetricsBySummaryId(summaryId)
            val sections = summarySectionRepository.getSectionsBySummaryId(summaryId)
            _uiState.update { state ->
                val selectedItem = state.selectedItem
                if (selectedItem?.id != summaryId) {
                    state
                } else {
                    state.copy(
                        selectedItem = selectedItem.copy(
                            metrics = metrics.toMetricGroupsUi(),
                            sections = sections.map {
                                SummarySectionUi(
                                    title = it.title,
                                    body = it.body
                                )
                            }
                        )
                    )
                }
            }
        }
    }

    fun onBackToList() {
        _uiState.update { state ->
            state.copy(selectedItem = null)
        }
    }

    private fun Summary.toSummaryListItemUi(): SummaryListItemUi = SummaryListItemUi(
        id = id,
        summaryType = summaryType,
        summaryTypeLabel = summaryTypeLabel(summaryType),
        periodStartLogDate = periodStartLogDate,
        periodEndLogDate = periodEndLogDate,
        aiComment = aiComment
    )

    private fun List<SummaryMetric>.toMetricGroupsUi(): List<SummaryMetricGroupUi> =
        groupBy { it.metricType }
            .toSortedMap(compareBy { metricTypeSortOrder(it) })
            .mapNotNull { (metricType, metrics) ->
                val title = metricTypeTitle(metricType) ?: return@mapNotNull null
                SummaryMetricGroupUi(
                    title = title,
                    items = metrics
                        .sortedWith(compareByDescending<SummaryMetric> { it.value }.thenBy { it.label })
                        .map {
                            SummaryMetricItemUi(
                                label = it.label,
                                valueText = MetricValueFormat.format(it.value)
                            )
                        }
                )
            }

    private fun metricTypeTitle(metricType: String): String? = when (metricType) {
        MetricType.TAG_COUNT -> "タグ"
        MetricType.PERSON_COUNT -> "人物"
        MetricType.EMOTION_COUNT -> "感情"
        MetricType.EPISODE_SCORE -> "印象的な出来事"
        else -> null
    }

    private fun metricTypeSortOrder(metricType: String): Int = when (metricType) {
        MetricType.TAG_COUNT -> 0
        MetricType.PERSON_COUNT -> 1
        MetricType.EMOTION_COUNT -> 2
        MetricType.EPISODE_SCORE -> 3
        else -> 100
    }

    private fun summaryTypeLabel(summaryType: String): String = when (summaryType) {
        SummaryType.DAILY -> "日次サマリー"
        SummaryType.WEEKLY -> "週次サマリー"
        SummaryType.MONTHLY -> "月次サマリー"
        else -> "サマリー"
    }

    private companion object {
        const val TAG = "NikkiSummary"
        val MetricValueFormat = DecimalFormat("0.##")
    }
}

class SummaryListViewModelFactory(
    private val summaryRepository: SummaryRepository,
    private val summaryMetricRepository: SummaryMetricRepository,
    private val summarySectionRepository: SummarySectionRepository,
    private val generateDailySummariesWithTagsUseCase: GenerateDailySummariesWithTagsUseCase,
    private val generateWeeklySummaryUseCase: GenerateWeeklySummaryUseCase,
    private val generateMonthlySummaryUseCase: GenerateMonthlySummaryUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SummaryListViewModel::class.java)) {
            return SummaryListViewModel(
                summaryRepository = summaryRepository,
                summaryMetricRepository = summaryMetricRepository,
                summarySectionRepository = summarySectionRepository,
                generateDailySummariesWithTagsUseCase = generateDailySummariesWithTagsUseCase,
                generateWeeklySummaryUseCase = generateWeeklySummaryUseCase,
                generateMonthlySummaryUseCase = generateMonthlySummaryUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

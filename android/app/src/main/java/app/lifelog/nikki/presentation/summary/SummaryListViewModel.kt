package app.lifelog.nikki.presentation.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.MetricType
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryMetric
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.SummaryMetricRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.usecase.GenerateDailySummariesWithTagsUseCase
import java.text.DecimalFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SummaryListViewModel(
    private val summaryRepository: SummaryRepository,
    private val summaryMetricRepository: SummaryMetricRepository,
    private val generateDailySummariesWithTagsUseCase: GenerateDailySummariesWithTagsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SummaryListUiState())
    val uiState: StateFlow<SummaryListUiState> = _uiState

    init {
        viewModelScope.launch {
            summaryRepository.observeSummariesByType(SummaryType.DAILY).collect { summaries ->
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
                    dailySummaryGeneration = DailySummaryGenerationUiState(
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
                            dailySummaryGeneration = DailySummaryGenerationUiState(
                                message = if (result.generatedSummaryCount == 0) {
                                    "生成対象の日次サマリーはありません"
                                } else {
                                    "タグ${result.generatedTagCount}件、日次サマリー${result.generatedSummaryCount}件を生成しました"
                                }
                            )
                        )
                    }
                },
                onFailure = {
                    _uiState.update { state ->
                        state.copy(
                            dailySummaryGeneration = DailySummaryGenerationUiState(
                                message = "タグまたは日次サマリー生成に失敗しました",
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
            _uiState.update { state ->
                val selectedItem = state.selectedItem
                if (selectedItem?.id != summaryId) {
                    state
                } else {
                    state.copy(
                        selectedItem = selectedItem.copy(metrics = metrics.toMetricGroupsUi())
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
        periodStartLogDate = periodStartLogDate,
        periodEndLogDate = periodEndLogDate,
        bodyPreview = body.lineSequence().firstOrNull().orEmpty(),
        body = body,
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

    private companion object {
        val MetricValueFormat = DecimalFormat("0.##")
    }
}

class SummaryListViewModelFactory(
    private val summaryRepository: SummaryRepository,
    private val summaryMetricRepository: SummaryMetricRepository,
    private val generateDailySummariesWithTagsUseCase: GenerateDailySummariesWithTagsUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SummaryListViewModel::class.java)) {
            return SummaryListViewModel(
                summaryRepository = summaryRepository,
                summaryMetricRepository = summaryMetricRepository,
                generateDailySummariesWithTagsUseCase = generateDailySummariesWithTagsUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

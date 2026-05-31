package app.lifelog.nikki.presentation.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.SummaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SummaryListViewModel(
    private val summaryRepository: SummaryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SummaryListUiState())
    val uiState: StateFlow<SummaryListUiState> = _uiState

    init {
        viewModelScope.launch {
            summaryRepository.observeSummariesByType(SummaryType.DAILY).collect { summaries ->
                _uiState.update { state ->
                    val items = summaries.map { it.toSummaryListItemUi() }
                    SummaryListUiState(
                        items = items,
                        selectedItem = state.selectedItem?.let { selected ->
                            items.firstOrNull { it.id == selected.id }
                        }
                    )
                }
            }
        }
    }

    fun onSummarySelected(summaryId: String) {
        _uiState.update { state ->
            state.copy(
                selectedItem = state.items.firstOrNull { it.id == summaryId }
            )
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
}

class SummaryListViewModelFactory(
    private val summaryRepository: SummaryRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SummaryListViewModel::class.java)) {
            return SummaryListViewModel(summaryRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

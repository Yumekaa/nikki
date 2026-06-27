package app.lifelog.nikki.presentation.summary

import app.lifelog.nikki.presentation.OperationState
import java.time.LocalDate

data class SummaryListUiState(
    val items: List<SummaryListItemUi> = emptyList(),
    val selectedItem: SummaryListItemUi? = null,
    val summaryGeneration: SummaryGenerationUiState = SummaryGenerationUiState()
)

data class SummaryListItemUi(
    val id: String,
    val summaryType: String,
    val summaryTypeLabel: String,
    val periodStartLogDate: LocalDate,
    val periodEndLogDate: LocalDate,
    val aiComment: String?,
    val metrics: List<SummaryMetricGroupUi> = emptyList(),
    val sections: List<SummarySectionUi> = emptyList()
)

data class SummarySectionUi(
    val title: String,
    val body: String
)

data class SummaryMetricGroupUi(
    val title: String,
    val items: List<SummaryMetricItemUi>
)

data class SummaryMetricItemUi(
    val label: String,
    val valueText: String
)

data class SummaryGenerationUiState(
    val operation: OperationState = OperationState.Idle
) {
    val isGenerating: Boolean get() = operation is OperationState.Loading
    val message: String? get() = when (operation) {
        OperationState.Idle -> null
        is OperationState.Loading -> operation.message
        is OperationState.Success -> operation.message
        is OperationState.Error -> operation.message
    }
    val isError: Boolean get() = operation is OperationState.Error
}

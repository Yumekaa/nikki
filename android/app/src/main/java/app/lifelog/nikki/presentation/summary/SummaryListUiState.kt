package app.lifelog.nikki.presentation.summary

import java.time.LocalDate

data class SummaryListUiState(
    val items: List<SummaryListItemUi> = emptyList(),
    val selectedItem: SummaryListItemUi? = null
)

data class SummaryListItemUi(
    val id: String,
    val periodStartLogDate: LocalDate,
    val periodEndLogDate: LocalDate,
    val bodyPreview: String,
    val body: String,
    val aiComment: String?,
    val metrics: List<SummaryMetricGroupUi> = emptyList()
)

data class SummaryMetricGroupUi(
    val title: String,
    val items: List<SummaryMetricItemUi>
)

data class SummaryMetricItemUi(
    val label: String,
    val valueText: String
)

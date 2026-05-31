package app.lifelog.nikki.presentation.summary

import java.time.LocalDate

data class SummaryListUiState(
    val items: List<SummaryListItemUi> = emptyList()
)

data class SummaryListItemUi(
    val id: String,
    val periodStartLogDate: LocalDate,
    val periodEndLogDate: LocalDate,
    val bodyPreview: String,
    val aiComment: String?
)

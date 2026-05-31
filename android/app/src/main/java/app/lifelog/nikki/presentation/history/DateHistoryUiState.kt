package app.lifelog.nikki.presentation.history

import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import java.time.LocalDate

data class DateHistoryUiState(
    val items: List<DateHistoryItemUi> = emptyList(),
    val selectedItem: DateHistoryDetailUi? = null
)

data class DateHistoryItemUi(
    val logDate: LocalDate,
    val previewText: String,
    val messageCount: Int,
    val tags: List<String> = emptyList()
)

data class DateHistoryDetailUi(
    val logDate: LocalDate,
    val messages: List<TodayChatMessageUi>
)

package app.lifelog.nikki.presentation.history

import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import java.time.LocalDate

data class DateHistoryUiState(
    val items: List<DateHistoryItemUi> = emptyList(),
    val selectedLogDate: LocalDate? = null,
    val selectedMessages: List<TodayChatMessageUi> = emptyList()
)

data class DateHistoryItemUi(
    val logDate: LocalDate,
    val previewText: String,
    val messageCount: Int
)

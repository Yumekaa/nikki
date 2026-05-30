package app.lifelog.nikki.presentation.chat

import app.lifelog.nikki.ui.screen.chat.TodayChatMessageUi
import java.time.LocalDate

data class TodayChatUiState(
    val logDate: LocalDate,
    val messages: List<TodayChatMessageUi> = emptyList(),
    val inputText: String = "",
    val replyNotRequired: Boolean = false
)

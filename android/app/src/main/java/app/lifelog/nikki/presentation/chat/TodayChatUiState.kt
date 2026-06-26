package app.lifelog.nikki.presentation.chat

import java.time.LocalDate

data class TodayChatUiState(
    val logDate: LocalDate,
    val messages: List<TodayChatMessageUi> = emptyList(),
    val inputText: String = "",
    val replyNotRequired: Boolean = false,
    val aiErrorMessage: String? = null,
    val isAiLoading: Boolean = false
)

package app.lifelog.nikki.presentation.chat

import app.lifelog.nikki.presentation.OperationState
import java.time.LocalDate

data class TodayChatUiState(
    val logDate: LocalDate,
    val messages: List<TodayChatMessageUi> = emptyList(),
    val inputText: String = "",
    val replyNotRequired: Boolean = false,
    val sendOperation: OperationState = OperationState.Idle
) {
    val aiErrorMessage: String?
        get() = (sendOperation as? OperationState.Error)?.message
    val isAiLoading: Boolean
        get() = sendOperation is OperationState.Loading
}

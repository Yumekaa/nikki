package app.lifelog.nikki.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DateHistoryViewModel(
    private val messageRepository: MessageRepository
) : ViewModel() {
    private var historyMessages: List<Message> = emptyList()
    private val _uiState = MutableStateFlow(DateHistoryUiState())
    val uiState: StateFlow<DateHistoryUiState> = _uiState

    init {
        viewModelScope.launch {
            messageRepository.observeMessagesForHistory().collect { messages ->
                historyMessages = messages
                _uiState.update { state ->
                    buildUiState(
                        messages = messages,
                        selectedLogDate = state.selectedLogDate
                    )
                }
            }
        }
    }

    fun onDateSelected(logDate: LocalDate) {
        _uiState.update {
            buildUiState(
                messages = historyMessages,
                selectedLogDate = logDate
            )
        }
    }

    private fun buildUiState(
        messages: List<Message>,
        selectedLogDate: LocalDate?
    ): DateHistoryUiState {
        val groupedMessages = messages.groupBy { it.logDate }
        val items = groupedMessages.entries
            .sortedByDescending { it.key }
            .map { (logDate, dayMessages) ->
                DateHistoryItemUi(
                    logDate = logDate,
                    previewText = dayMessages.firstOrNull()?.text.orEmpty(),
                    messageCount = dayMessages.size
                )
            }
        val nextSelectedLogDate = selectedLogDate?.takeIf { groupedMessages.containsKey(it) }
            ?: items.firstOrNull()?.logDate
        val selectedMessages = groupedMessages[nextSelectedLogDate]
            .orEmpty()
            .map { it.toTodayChatMessageUi() }

        return DateHistoryUiState(
            items = items,
            selectedLogDate = nextSelectedLogDate,
            selectedMessages = selectedMessages
        )
    }

    private fun Message.toTodayChatMessageUi(): TodayChatMessageUi =
        TodayChatMessageUi(
            id = id,
            role = if (role == MessageRole.ASSISTANT) {
                TodayChatMessageRole.Assistant
            } else {
                TodayChatMessageRole.User
            },
            text = text
        )
}

class DateHistoryViewModelFactory(
    private val messageRepository: MessageRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DateHistoryViewModel::class.java)) {
            return DateHistoryViewModel(messageRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

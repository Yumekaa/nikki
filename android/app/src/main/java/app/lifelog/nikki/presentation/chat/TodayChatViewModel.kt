package app.lifelog.nikki.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.service.LogDateCalculator
import app.lifelog.nikki.domain.usecase.AiChatNotConfiguredException
import app.lifelog.nikki.domain.usecase.SendChatMessageUseCase
import app.lifelog.nikki.presentation.OperationState
import java.time.Clock
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodayChatViewModel(
    private val messageRepository: MessageRepository,
    private val sendChatMessageUseCase: SendChatMessageUseCase,
    clock: Clock = Clock.systemUTC()
) : ViewModel() {
    private val logDate = LogDateCalculator.calculateLogDate(
        createdAt = clock.instant(),
        zoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID)
    )
    private val _uiState = MutableStateFlow(TodayChatUiState(logDate = logDate))
    val uiState: StateFlow<TodayChatUiState> = _uiState

    init {
        viewModelScope.launch {
            messageRepository.observeMessagesByLogDate(logDate).collect { messages ->
                _uiState.update { state ->
                    state.copy(
                        messages = messages.map { message ->
                            TodayChatMessageUi(
                                id = message.id,
                                role = if (message.role == MessageRole.ASSISTANT) {
                                    TodayChatMessageRole.Assistant
                                } else {
                                    TodayChatMessageRole.User
                                },
                                text = message.text
                            )
                        }
                    )
                }
            }
        }
    }

    fun onInputTextChange(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun onReplyNotRequiredChange(replyNotRequired: Boolean) {
        _uiState.update { it.copy(replyNotRequired = replyNotRequired) }
    }

    fun onSendClick() {
        val state = _uiState.value
        val text = state.inputText.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(inputText = "", sendOperation = OperationState.Loading())
            }
            runCatching {
                sendChatMessageUseCase.send(
                    logDate = state.logDate,
                    text = text,
                    replyRequested = !state.replyNotRequired
                )
            }.fold(
                onSuccess = {
                    _uiState.update { current ->
                        current.copy(sendOperation = OperationState.Success())
                    }
                },
                onFailure = { error ->
                    _uiState.update { current ->
                        current.copy(
                            sendOperation = OperationState.Error(
                                if (error is AiChatNotConfiguredException) {
                                    AI_NOT_CONFIGURED_MESSAGE
                                } else {
                                    AI_ERROR_MESSAGE
                                }
                            )
                        )
                    }
                }
            )
        }
    }

    private companion object {
        const val AI_ERROR_MESSAGE = "AI応答に失敗しました。ログは保存済みです。"
        const val AI_NOT_CONFIGURED_MESSAGE = "AI接続が設定されていません。ログは保存済みです。"
    }
}

class TodayChatViewModelFactory(
    private val messageRepository: MessageRepository,
    private val sendChatMessageUseCase: SendChatMessageUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodayChatViewModel::class.java)) {
            return TodayChatViewModel(messageRepository, sendChatMessageUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

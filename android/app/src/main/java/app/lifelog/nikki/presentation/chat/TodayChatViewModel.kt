package app.lifelog.nikki.presentation.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.repository.AiChatRepository
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.PromptProfileRepository
import app.lifelog.nikki.domain.usecase.BuildChatContextUseCase
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodayChatViewModel(
    private val messageRepository: MessageRepository,
    private val promptProfileRepository: PromptProfileRepository,
    private val aiChatRepository: AiChatRepository? = null,
    private val buildChatContextUseCase: BuildChatContextUseCase? = null
) : ViewModel() {
    private val logDate: LocalDate = LocalDate.now(
        ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID)
    )

    private val _uiState = MutableStateFlow(
        TodayChatUiState(logDate = logDate)
    )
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
        _uiState.update { state ->
            state.copy(inputText = text)
        }
    }

    fun onReplyNotRequiredChange(replyNotRequired: Boolean) {
        _uiState.update { state ->
            state.copy(replyNotRequired = replyNotRequired)
        }
    }

    fun onSendClick() {
        val state = _uiState.value
        val text = state.inputText.trim()

        if (text.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(aiErrorMessage = null)
            }
            val now = Instant.now()
            val savedMessage = messageRepository.saveMessage(
                Message(
                    id = UUID.randomUUID().toString(),
                    logDate = state.logDate,
                    role = MessageRole.USER,
                    text = text,
                    replyRequested = !state.replyNotRequired,
                    source = Source.ANDROID,
                    createdAt = now,
                    updatedAt = now
                )
            )
            _uiState.update { current ->
                current.copy(inputText = "")
            }

            saveAssistantMessageIfNeeded(savedMessage)
        }
    }

    private suspend fun saveAssistantMessageIfNeeded(savedMessage: Message) {
        val chatRepository = aiChatRepository
        if (chatRepository == null) {
            Log.e(TAG, "AI chat repository is not configured. Check NIKKI_API_BASE_URL.")
            return
        }
        val dailyThreadId = savedMessage.dailyThreadId
        if (dailyThreadId == null) {
            Log.e(TAG, "Saved message has no dailyThreadId. messageId=${savedMessage.id}")
            return
        }

        if (!savedMessage.replyRequested) {
            Log.d(TAG, "Assistant reply skipped because replyRequested=false. messageId=${savedMessage.id}")
            return
        }

        _uiState.update { current ->
            current.copy(isAiLoading = true)
        }

        try {
            val contextMessages = messageRepository.getMessagesByLogDate(savedMessage.logDate)
            val promptProfileId = promptProfileRepository
                .observeSelectedChatPromptProfileId()
                .first()
            val systemPrompt = promptProfileRepository
                .observeChatSystemPrompt()
                .first()
            val chatContext = buildChatContextUseCase?.build(savedMessage.logDate)
                ?: ChatContext()
            val assistantReplyResult = chatRepository.requestAssistantMessage(
                dailyThreadId = dailyThreadId,
                logDate = savedMessage.logDate,
                promptProfileId = promptProfileId,
                systemPrompt = systemPrompt,
                messages = contextMessages,
                context = chatContext
            )

            if (assistantReplyResult.isFailure) {
                Log.e(
                    TAG,
                    "Assistant reply request failed. messageId=${savedMessage.id}",
                    assistantReplyResult.exceptionOrNull()
                )
                _uiState.update { current ->
                    current.copy(aiErrorMessage = AI_ERROR_MESSAGE)
                }
                return
            }

            val assistantReply = assistantReplyResult.getOrThrow()

            // サーバーの createdAt はデバイスとの時計ずれでユーザー発言より古くなり得る。
            // メッセージは createdAt 昇順で並ぶため、AI返答受信時のクライアント時刻で上書きし、
            // 必ずユーザー発言の後に並ぶようにする。
            val assistantCreatedAt = Instant.now()

            messageRepository.saveMessage(
                Message(
                    id = assistantReply.id,
                    dailyThreadId = dailyThreadId,
                    logDate = savedMessage.logDate,
                    role = MessageRole.ASSISTANT,
                    text = assistantReply.text,
                    replyRequested = false,
                    source = Source.ANDROID,
                    createdAt = assistantCreatedAt,
                    updatedAt = assistantCreatedAt
                )
            )
            _uiState.update { current ->
                current.copy(aiErrorMessage = null)
            }
        } finally {
            _uiState.update { current ->
                current.copy(isAiLoading = false)
            }
        }
    }

    private companion object {
        const val TAG = "NikkiChat"
        const val AI_ERROR_MESSAGE = "AI応答に失敗しました。ログは保存済みです。"
    }
}

class TodayChatViewModelFactory(
    private val messageRepository: MessageRepository,
    private val promptProfileRepository: PromptProfileRepository,
    private val aiChatRepository: AiChatRepository? = null,
    private val buildChatContextUseCase: BuildChatContextUseCase? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodayChatViewModel::class.java)) {
            return TodayChatViewModel(
                messageRepository = messageRepository,
                promptProfileRepository = promptProfileRepository,
                aiChatRepository = aiChatRepository,
                buildChatContextUseCase = buildChatContextUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

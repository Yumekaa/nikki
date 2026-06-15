package app.lifelog.nikki.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import app.lifelog.nikki.domain.repository.TagRepository
import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DateHistoryViewModel(
    private val messageRepository: MessageRepository,
    private val tagRepository: TagRepository? = null,
    private val tagGenerationRepository: TagGenerationRepository? = null
) : ViewModel() {
    private var historyMessages: List<Message> = emptyList()
    private val _uiState = MutableStateFlow(DateHistoryUiState())
    val uiState: StateFlow<DateHistoryUiState> = _uiState

    init {
        viewModelScope.launch {
            messageRepository.observeMessagesForHistory().collect { messages ->
                historyMessages = messages
                _uiState.value =
                    buildUiState(
                        messages = messages,
                        selectedLogDate = _uiState.value.selectedItem?.logDate
                    )
            }
        }
    }

    fun onDateSelected(logDate: LocalDate) {
        viewModelScope.launch {
            val detailUi = buildDetailUi(
                messages = historyMessages,
                logDate = logDate
            )
            _uiState.update {
                it.copy(selectedItem = detailUi)
            }
        }
    }

    fun onGenerateTagsClick() {
        val selectedLogDate = _uiState.value.selectedItem?.logDate ?: return

        viewModelScope.launch {
            val messagesForDay = historyMessages.filter { it.logDate == selectedLogDate }
            val dailyThreadId = messagesForDay.firstOrNull()?.dailyThreadId
            if (messagesForDay.none { it.role == MessageRole.USER } || dailyThreadId == null) {
                updateTagGenerationState(
                    logDate = selectedLogDate,
                    tagGeneration = TagGenerationUiState(
                        message = "タグ生成対象のログがありません"
                    )
                )
                return@launch
            }

            val generationRepository = tagGenerationRepository
            val localTagRepository = tagRepository
            if (generationRepository == null || localTagRepository == null) {
                updateTagGenerationState(
                    logDate = selectedLogDate,
                    tagGeneration = TagGenerationUiState(
                        message = "タグ生成の接続設定がありません",
                        isError = true
                    )
                )
                return@launch
            }

            updateTagGenerationState(
                logDate = selectedLogDate,
                tagGeneration = TagGenerationUiState(
                    isGenerating = true,
                    message = "タグ生成中..."
                )
            )

            val existingTags = localTagRepository.getExistingTagCandidates(
                startLogDate = selectedLogDate.minusDays(TAG_CANDIDATE_LOOKBACK_DAYS - 1),
                endLogDate = selectedLogDate,
                limit = EXISTING_TAG_CANDIDATE_LIMIT
            )
            val result = generationRepository.generateTags(
                dailyThreadId = dailyThreadId,
                logDate = selectedLogDate,
                messages = messagesForDay,
                existingTags = existingTags
            )

            result.fold(
                onSuccess = { generatedTags ->
                    localTagRepository.saveGeneratedTags(generatedTags)
                    refreshUiState(
                        selectedLogDate = selectedLogDate,
                        tagGeneration = TagGenerationUiState(
                            message = if (generatedTags.isEmpty()) {
                                "追加できるタグはありませんでした"
                            } else {
                                "タグを${generatedTags.size}件生成しました"
                            }
                        )
                    )
                },
                onFailure = {
                    updateTagGenerationState(
                        logDate = selectedLogDate,
                        tagGeneration = TagGenerationUiState(
                            message = "タグ生成に失敗しました",
                            isError = true
                        )
                    )
                }
            )
        }
    }

    fun onBackToList() {
        _uiState.update {
            it.copy(selectedItem = null)
        }
    }

    private suspend fun buildUiState(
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
                    messageCount = dayMessages.size,
                    tags = tagRepository
                        ?.getTagNamesByLogDate(logDate = logDate)
                        .orEmpty()
                )
            }
        val currentTagGeneration = _uiState.value.selectedItem?.tagGeneration
            ?: TagGenerationUiState()
        val selectedItem = selectedLogDate
            ?.takeIf { groupedMessages.containsKey(it) }
            ?.let { logDate ->
                buildDetailUi(
                    messages = messages,
                    logDate = logDate,
                    tagGeneration = currentTagGeneration
                )
            }

        return DateHistoryUiState(
            items = items,
            selectedItem = selectedItem
        )
    }

    private suspend fun buildDetailUi(
        messages: List<Message>,
        logDate: LocalDate,
        tagGeneration: TagGenerationUiState = TagGenerationUiState()
    ): DateHistoryDetailUi =
        DateHistoryDetailUi(
            logDate = logDate,
            messages = messages
                .filter { it.logDate == logDate }
                .map { it.toTodayChatMessageUi() },
            tags = tagRepository
                ?.getTagNamesByLogDate(logDate = logDate)
                .orEmpty(),
            tagGeneration = tagGeneration
        )

    private suspend fun refreshUiState(
        selectedLogDate: LocalDate,
        tagGeneration: TagGenerationUiState
    ) {
        _uiState.value = buildUiState(
            messages = historyMessages,
            selectedLogDate = selectedLogDate
        ).copy(
            selectedItem = buildDetailUi(
                messages = historyMessages,
                logDate = selectedLogDate,
                tagGeneration = tagGeneration
            )
        )
    }

    private suspend fun updateTagGenerationState(
        logDate: LocalDate,
        tagGeneration: TagGenerationUiState
    ) {
        _uiState.update { current ->
            current.copy(
                selectedItem = current.selectedItem?.let { selectedItem ->
                    if (selectedItem.logDate == logDate) {
                        selectedItem.copy(tagGeneration = tagGeneration)
                    } else {
                        selectedItem
                    }
                }
            )
        }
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
    private val messageRepository: MessageRepository,
    private val tagRepository: TagRepository? = null,
    private val tagGenerationRepository: TagGenerationRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DateHistoryViewModel::class.java)) {
            return DateHistoryViewModel(
                messageRepository = messageRepository,
                tagRepository = tagRepository,
                tagGenerationRepository = tagGenerationRepository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

private const val TAG_CANDIDATE_LOOKBACK_DAYS = 14L
private const val EXISTING_TAG_CANDIDATE_LIMIT = 10

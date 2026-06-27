package app.lifelog.nikki.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.TagRepository
import app.lifelog.nikki.domain.usecase.GenerateRecentMissingTagsUseCase
import app.lifelog.nikki.domain.usecase.GenerateTagsForLogDateUseCase
import app.lifelog.nikki.domain.usecase.TagGenerationResult
import app.lifelog.nikki.presentation.OperationState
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
    private val generateTagsForLogDateUseCase: GenerateTagsForLogDateUseCase? = null,
    private val generateRecentMissingTagsUseCase: GenerateRecentMissingTagsUseCase? = null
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
            updateTagGenerationState(
                logDate = selectedLogDate,
                tagGeneration = TagGenerationUiState(OperationState.Loading("タグ生成中..."))
            )
            runCatching {
                checkNotNull(generateTagsForLogDateUseCase).generate(selectedLogDate)
            }.fold(
                onSuccess = { result ->
                    val message = when (result) {
                        TagGenerationResult.NoTarget -> "タグ生成対象のログがありません"
                        is TagGenerationResult.Generated -> if (result.tagCount == 0) {
                            "追加できるタグはありませんでした"
                        } else {
                            "タグを${result.tagCount}件生成しました"
                        }
                    }
                    refreshUiState(
                        selectedLogDate = selectedLogDate,
                        tagGeneration = TagGenerationUiState(OperationState.Success(message))
                    )
                },
                onFailure = {
                    updateTagGenerationState(
                        logDate = selectedLogDate,
                        tagGeneration = TagGenerationUiState(
                            OperationState.Error("タグ生成に失敗しました")
                        )
                    )
                }
            )
        }
    }

    fun onGenerateMissingTagsClick() {
        viewModelScope.launch {
            updateBulkTagGenerationState(
                TagGenerationUiState(OperationState.Loading("未生成タグをまとめて生成中..."))
            )
            runCatching {
                checkNotNull(generateRecentMissingTagsUseCase).generate()
            }.fold(
                onSuccess = { result ->
                    val message = if (result.targetDayCount == 0) {
                        "タグ生成対象の日はありません"
                    } else if (result.generatedTagCount == 0) {
                        "追加できるタグはありませんでした"
                    } else {
                        "${result.generatedDayCount}日分、タグを${result.generatedTagCount}件生成しました"
                    }
                    refreshUiState(
                        selectedLogDate = _uiState.value.selectedItem?.logDate,
                        bulkTagGeneration = TagGenerationUiState(OperationState.Success(message))
                    )
                },
                onFailure = {
                    refreshUiState(
                        selectedLogDate = _uiState.value.selectedItem?.logDate,
                        bulkTagGeneration = TagGenerationUiState(
                            OperationState.Error("未生成タグの一括生成に失敗しました")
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
            selectedItem = selectedItem,
            bulkTagGeneration = _uiState.value.bulkTagGeneration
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
        refreshUiState(
            selectedLogDate = selectedLogDate,
            selectedTagGeneration = tagGeneration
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

    private fun updateBulkTagGenerationState(tagGeneration: TagGenerationUiState) {
        _uiState.update { current ->
            current.copy(bulkTagGeneration = tagGeneration)
        }
    }

    private suspend fun refreshUiState(
        selectedLogDate: LocalDate?,
        selectedTagGeneration: TagGenerationUiState? = null,
        bulkTagGeneration: TagGenerationUiState = _uiState.value.bulkTagGeneration
    ) {
        val nextState = buildUiState(
            messages = historyMessages,
            selectedLogDate = selectedLogDate
        )
        _uiState.value = nextState.copy(
            selectedItem = selectedLogDate?.let { logDate ->
                buildDetailUi(
                    messages = historyMessages,
                    logDate = logDate,
                    tagGeneration = selectedTagGeneration
                        ?: nextState.selectedItem?.tagGeneration
                        ?: TagGenerationUiState()
                )
            },
            bulkTagGeneration = bulkTagGeneration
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
    private val messageRepository: MessageRepository,
    private val tagRepository: TagRepository? = null,
    private val generateTagsForLogDateUseCase: GenerateTagsForLogDateUseCase,
    private val generateRecentMissingTagsUseCase: GenerateRecentMissingTagsUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DateHistoryViewModel::class.java)) {
            return DateHistoryViewModel(
                messageRepository = messageRepository,
                tagRepository = tagRepository,
                generateTagsForLogDateUseCase = generateTagsForLogDateUseCase,
                generateRecentMissingTagsUseCase = generateRecentMissingTagsUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

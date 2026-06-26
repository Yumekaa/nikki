package app.lifelog.nikki.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import app.lifelog.nikki.domain.repository.TagRepository
import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DateHistoryViewModel(
    private val messageRepository: MessageRepository,
    private val tagRepository: TagRepository? = null,
    private val tagGenerationRepository: TagGenerationRepository? = null,
    private val zoneId: ZoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID),
    private val nowProvider: () -> Instant = { Instant.now() }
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
            if (!hasUserMessagesForLogDate(selectedLogDate)) {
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

            val result = generateTagsForLogDate(
                logDate = selectedLogDate,
                generationRepository = generationRepository,
                localTagRepository = localTagRepository
            )

            result.fold(
                onSuccess = { generatedTagCount ->
                    refreshUiState(
                        selectedLogDate = selectedLogDate,
                        tagGeneration = TagGenerationUiState(
                            message = if (generatedTagCount == 0) {
                                "追加できるタグはありませんでした"
                            } else {
                                "タグを${generatedTagCount}件生成しました"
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

    fun onGenerateMissingTagsClick() {
        viewModelScope.launch {
            val generationRepository = tagGenerationRepository
            val localTagRepository = tagRepository
            if (generationRepository == null || localTagRepository == null) {
                updateBulkTagGenerationState(
                    TagGenerationUiState(
                        message = "タグ生成の接続設定がありません",
                        isError = true
                    )
                )
                return@launch
            }

            updateBulkTagGenerationState(
                TagGenerationUiState(
                    isGenerating = true,
                    message = "未生成タグをまとめて生成中..."
                )
            )

            val targetLogDates = findRecentUntaggedLogDates(localTagRepository)
            if (targetLogDates.isEmpty()) {
                updateBulkTagGenerationState(
                    TagGenerationUiState(message = "タグ生成対象の日はありません")
                )
                return@launch
            }

            var generatedDayCount = 0
            var generatedTagCount = 0

            for (logDate in targetLogDates) {
                generateTagsForLogDate(
                    logDate = logDate,
                    generationRepository = generationRepository,
                    localTagRepository = localTagRepository
                ).fold(
                    onSuccess = { tagCount ->
                        generatedDayCount += 1
                        generatedTagCount += tagCount
                    },
                    onFailure = {
                        refreshUiState(
                            selectedLogDate = _uiState.value.selectedItem?.logDate,
                            bulkTagGeneration = TagGenerationUiState(
                                message = "未生成タグの一括生成に失敗しました",
                                isError = true
                            )
                        )
                        return@launch
                    }
                )
            }

            refreshUiState(
                selectedLogDate = _uiState.value.selectedItem?.logDate,
                bulkTagGeneration = TagGenerationUiState(
                    message = if (generatedTagCount == 0) {
                        "追加できるタグはありませんでした"
                    } else {
                        "${generatedDayCount}日分、タグを${generatedTagCount}件生成しました"
                    }
                )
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

    private suspend fun findRecentUntaggedLogDates(
        localTagRepository: TagRepository
    ): List<LocalDate> {
        val recentLogDates = getRecentCompletedLogDates()
        val logDatesWithUserMessages = historyMessages
            .filter { it.role == MessageRole.USER }
            .map { it.logDate }
            .toSet()

        return recentLogDates.filter { logDate ->
            logDatesWithUserMessages.contains(logDate) &&
                localTagRepository.getTagNamesByLogDate(logDate).isEmpty()
        }
    }

    private fun getRecentCompletedLogDates(): List<LocalDate> {
        val latestCompletedLogDate = latestCompletedLogDate(nowProvider())

        return (0 until BULK_TAG_GENERATION_LIMIT_DAYS)
            .map { latestCompletedLogDate.minusDays(it.toLong()) }
    }

    private fun latestCompletedLogDate(now: Instant): LocalDate {
        val localNow = ZonedDateTime.ofInstant(now, zoneId)
        val boundaryHour = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES / MINUTES_PER_HOUR
        val boundaryMinute = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES % MINUTES_PER_HOUR
        val todayBoundary = localNow.toLocalDate().atTime(boundaryHour, boundaryMinute).atZone(zoneId)

        return if (localNow.isBefore(todayBoundary)) {
            localNow.toLocalDate().minusDays(2)
        } else {
            localNow.toLocalDate().minusDays(1)
        }
    }

    private suspend fun generateTagsForLogDate(
        logDate: LocalDate,
        generationRepository: TagGenerationRepository,
        localTagRepository: TagRepository
    ): Result<Int> {
        val messagesForDay = historyMessages.filter { it.logDate == logDate }
        val dailyThreadId = messagesForDay.firstOrNull()?.dailyThreadId
            ?: return Result.success(0)
        val existingTags = localTagRepository.getExistingTagCandidates(
            startLogDate = logDate.minusDays(TAG_CANDIDATE_LOOKBACK_DAYS - 1),
            endLogDate = logDate,
            limit = EXISTING_TAG_CANDIDATE_LIMIT
        )

        return generationRepository.generateTags(
            dailyThreadId = dailyThreadId,
            logDate = logDate,
            messages = messagesForDay,
            existingTags = existingTags
        ).mapCatching { generatedTags ->
            localTagRepository.saveGeneratedTags(generatedTags)
            generatedTags.size
        }
    }

    private fun hasUserMessagesForLogDate(logDate: LocalDate): Boolean =
        historyMessages.any { message ->
            message.logDate == logDate && message.role == MessageRole.USER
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

// タグの再利用を効かせ集計できるようにするため、既存タグ候補は集計向けに広く渡す。
// 直近90日の頻出トピックを上位40件まで existingTags として送る。
private const val TAG_CANDIDATE_LOOKBACK_DAYS = 90L
private const val EXISTING_TAG_CANDIDATE_LIMIT = 40
private const val BULK_TAG_GENERATION_LIMIT_DAYS = 5
private const val MINUTES_PER_HOUR = 60

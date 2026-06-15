package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateDailySummariesWithTagsUseCaseTest {
    @Test
    fun generateRecentMissingSummariesWithTags_generatesTagsBeforeSummary() = runBlocking {
        val messageRepository = FakeMessageRepositoryForSummaryTags(
            messagesByLogDate = mapOf(
                LocalDate.parse("2026-04-26") to listOf(createMessage())
            )
        )
        val summaryRepository = FakeSummaryRepositoryForSummaryTags()
        val tagRepository = FakeTagRepositoryForSummaryTags()
        val tagGenerationRepository = FakeTagGenerationRepositoryForSummaryTags(
            result = Result.success(
                listOf(
                    GeneratedTag(
                        name = "#個人開発",
                        normalizedName = "個人開発",
                        messageIds = listOf("message-1"),
                        confidence = 0.9
                    )
                )
            )
        )
        val useCase = createUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            tagRepository = tagRepository,
            tagGenerationRepository = tagGenerationRepository
        )

        val actual = useCase.generateRecentMissingSummariesWithTags(
            limitDays = 1,
            now = Instant.parse("2026-04-26T19:00:00Z")
        )

        assertEquals(1, actual.generatedTagCount)
        assertEquals(1, actual.generatedSummaryCount)
        assertEquals(LocalDate.parse("2026-04-26"), tagGenerationRepository.requestedLogDates.single())
        assertEquals(listOf("#個人開発"), tagRepository.savedTags.map { it.name })
        assertEquals(1, summaryRepository.savedSummaries.size)
    }

    @Test
    fun generateRecentMissingSummariesWithTags_skipsTagGenerationWhenDayAlreadyHasTag() = runBlocking {
        val summaryRepository = FakeSummaryRepositoryForSummaryTags()
        val tagRepository = FakeTagRepositoryForSummaryTags(
            tagsByLogDate = mapOf(
                LocalDate.parse("2026-04-26") to listOf("#既存タグ")
            )
        )
        val tagGenerationRepository = FakeTagGenerationRepositoryForSummaryTags()
        val useCase = createUseCase(
            messageRepository = FakeMessageRepositoryForSummaryTags(
                messagesByLogDate = mapOf(
                    LocalDate.parse("2026-04-26") to listOf(createMessage())
                )
            ),
            summaryRepository = summaryRepository,
            tagRepository = tagRepository,
            tagGenerationRepository = tagGenerationRepository
        )

        val actual = useCase.generateRecentMissingSummariesWithTags(
            limitDays = 1,
            now = Instant.parse("2026-04-26T19:00:00Z")
        )

        assertEquals(0, actual.generatedTagCount)
        assertEquals(1, actual.generatedSummaryCount)
        assertTrue(tagGenerationRepository.requestedLogDates.isEmpty())
    }

    @Test
    fun generateRecentMissingSummariesWithTags_stopsBeforeSummaryWhenTagGenerationFails() = runBlocking {
        val summaryRepository = FakeSummaryRepositoryForSummaryTags()
        val useCase = createUseCase(
            messageRepository = FakeMessageRepositoryForSummaryTags(
                messagesByLogDate = mapOf(
                    LocalDate.parse("2026-04-26") to listOf(createMessage())
                )
            ),
            summaryRepository = summaryRepository,
            tagRepository = FakeTagRepositoryForSummaryTags(),
            tagGenerationRepository = FakeTagGenerationRepositoryForSummaryTags(
                result = Result.failure(IllegalStateException("tag failed"))
            )
        )

        val actual = runCatching {
            useCase.generateRecentMissingSummariesWithTags(
                limitDays = 1,
                now = Instant.parse("2026-04-26T19:00:00Z")
            )
        }

        assertTrue(actual.isFailure)
        assertTrue(summaryRepository.savedSummaries.isEmpty())
    }

    private fun createUseCase(
        messageRepository: MessageRepository,
        summaryRepository: SummaryRepository,
        tagRepository: TagRepository,
        tagGenerationRepository: TagGenerationRepository?
    ): GenerateDailySummariesWithTagsUseCase {
        val dailySummaryUseCase = GenerateDailySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            idProvider = { "summary-generated" },
            nowProvider = { Instant.parse("2026-04-26T19:00:00Z") }
        )

        return GenerateDailySummariesWithTagsUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            tagRepository = tagRepository,
            tagGenerationRepository = tagGenerationRepository,
            generateDailySummaryUseCase = dailySummaryUseCase,
            nowProvider = { Instant.parse("2026-04-26T19:00:00Z") }
        )
    }

    private fun createMessage(): Message = Message(
        id = "message-1",
        dailyThreadId = "daily-thread-1",
        logDate = LocalDate.parse("2026-04-26"),
        role = MessageRole.USER,
        text = "今日はタグとサマリーを試した",
        replyRequested = true,
        source = Source.ANDROID,
        createdAt = Instant.parse("2026-04-26T13:30:00Z"),
        updatedAt = Instant.parse("2026-04-26T13:30:00Z")
    )
}

private class FakeMessageRepositoryForSummaryTags(
    private val messagesByLogDate: Map<LocalDate, List<Message>> = emptyMap()
) : MessageRepository {
    override suspend fun saveMessage(message: Message): Message = message

    override suspend fun getOrCreateDailyThread(
        logDate: LocalDate,
        logDateZoneId: String,
        dayBoundaryMinutes: Int,
        ownerId: String
    ): DailyThread = throw UnsupportedOperationException()

    override suspend fun getMessagesByDailyThreadId(dailyThreadId: String): List<Message> =
        throw UnsupportedOperationException()

    override suspend fun getMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<Message> = messagesByLogDate[logDate].orEmpty()

    override fun observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>> =
        throw UnsupportedOperationException()

    override fun observeMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): Flow<List<Message>> = throw UnsupportedOperationException()

    override fun observeMessagesForHistory(ownerId: String): Flow<List<Message>> =
        throw UnsupportedOperationException()

    override suspend fun getMessagesByLogDateRange(
        start: LocalDate,
        endInclusive: LocalDate,
        ownerId: String
    ): List<Message> = throw UnsupportedOperationException()
}

private class FakeSummaryRepositoryForSummaryTags(
    private val existingSummaries: List<Summary> = emptyList()
) : SummaryRepository {
    val savedSummaries = mutableListOf<Summary>()

    override suspend fun saveSummary(summary: Summary): Summary {
        savedSummaries.add(summary)
        return summary
    }

    override suspend fun getSummariesByPeriod(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        ownerId: String
    ): List<Summary> = (existingSummaries + savedSummaries).filter {
        it.summaryType == summaryType &&
            it.periodStartLogDate == periodStartLogDate &&
            it.periodEndLogDate == periodEndLogDate
    }

    override suspend fun getRecentSummariesByType(
        summaryType: String,
        beforeLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<Summary> = (existingSummaries + savedSummaries)
        .filter { it.summaryType == summaryType && it.periodEndLogDate < beforeLogDate }
        .sortedByDescending { it.periodEndLogDate }
        .take(limit)

    override fun observeSummariesByType(
        summaryType: String,
        ownerId: String
    ): Flow<List<Summary>> = flowOf(
        (existingSummaries + savedSummaries).filter { it.summaryType == summaryType }
    )
}

private class FakeTagRepositoryForSummaryTags(
    private val tagsByLogDate: Map<LocalDate, List<String>> = emptyMap()
) : TagRepository {
    val savedTags = mutableListOf<GeneratedTag>()

    override suspend fun saveGeneratedTags(
        tags: List<GeneratedTag>,
        ownerId: String
    ) {
        savedTags.addAll(tags)
    }

    override suspend fun getTagNamesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<String> = tagsByLogDate[logDate].orEmpty()

    override suspend fun getExistingTagCandidates(
        startLogDate: LocalDate,
        endLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<ExistingTagCandidate> = listOf(
        ExistingTagCandidate(
            name = "#既存候補",
            normalizedName = "既存候補",
            usageCount = 2,
            lastUsedLogDate = endLogDate.minusDays(1)
        )
    )
}

private class FakeTagGenerationRepositoryForSummaryTags(
    private val result: Result<List<GeneratedTag>> = Result.success(emptyList())
) : TagGenerationRepository {
    val requestedLogDates = mutableListOf<LocalDate>()

    override suspend fun generateTags(
        dailyThreadId: String,
        logDate: LocalDate,
        messages: List<Message>,
        existingTags: List<ExistingTagCandidate>,
        promptProfileId: String
    ): Result<List<GeneratedTag>> {
        requestedLogDates.add(logDate)
        return result
    }
}

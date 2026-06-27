package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GenerateTagsUseCasesTest {
    @Test
    fun `single day generation reuses candidates and saves generated tags`() = runBlocking {
        val logDate = LocalDate.parse("2026-06-18")
        val messages = FakeMessageRepositoryForTags(
            listOf(createUserMessage("message-1", logDate))
        )
        val tags = FakeTagRepositoryForGeneration()
        val generator = FakeTagGenerationRepository()
        val useCase = GenerateTagsForLogDateUseCase(messages, tags, generator)

        val result = useCase.generate(logDate)

        assertEquals(TagGenerationResult.Generated(1), result)
        assertEquals(logDate.minusDays(89), tags.requestedCandidateStart)
        assertEquals(40, tags.requestedCandidateLimit)
        assertEquals(listOf("#個人開発"), tags.savedTags.map { it.name })
    }

    @Test
    fun `single day generation skips dates without user messages`() = runBlocking {
        val logDate = LocalDate.parse("2026-06-18")
        val messages = FakeMessageRepositoryForTags(emptyList())
        val generator = FakeTagGenerationRepository()
        val useCase = GenerateTagsForLogDateUseCase(
            messages,
            FakeTagRepositoryForGeneration(),
            generator
        )

        val result = useCase.generate(logDate)

        assertEquals(TagGenerationResult.NoTarget, result)
        assertEquals(0, generator.requestCount)
    }

    @Test
    fun `bulk generation targets only untagged completed dates in recent five days`() = runBlocking {
        val latestCompletedDate = LocalDate.parse("2026-06-17")
        val messages = FakeMessageRepositoryForTags(
            listOf(
                createUserMessage("message-1", latestCompletedDate),
                createUserMessage("message-2", latestCompletedDate.minusDays(1)),
                createUserMessage("message-old", latestCompletedDate.minusDays(5))
            )
        )
        val tags = FakeTagRepositoryForGeneration(
            taggedDates = setOf(latestCompletedDate.minusDays(1))
        )
        val singleDay = GenerateTagsForLogDateUseCase(
            messages,
            tags,
            FakeTagGenerationRepository()
        )
        val useCase = GenerateRecentMissingTagsUseCase(
            messageRepository = messages,
            tagRepository = tags,
            generateTagsForLogDateUseCase = singleDay,
            clock = Clock.fixed(
                Instant.parse("2026-06-18T18:59:00Z"),
                ZoneOffset.UTC
            )
        )

        val result = useCase.generate()

        assertEquals(1, result.targetDayCount)
        assertEquals(1, result.generatedDayCount)
        assertEquals(1, result.generatedTagCount)
    }

    private fun createUserMessage(id: String, logDate: LocalDate): Message =
        Message(
            id = id,
            dailyThreadId = "thread-$id",
            logDate = logDate,
            role = MessageRole.USER,
            text = "ログ",
            replyRequested = true,
            createdAt = Instant.EPOCH,
            updatedAt = Instant.EPOCH
        )
}

private class FakeMessageRepositoryForTags(
    private val messages: List<Message>
) : MessageRepository {
    override suspend fun saveMessage(message: Message): Message = message

    override suspend fun getMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<Message> = messages.filter { it.logDate == logDate }

    override fun observeMessagesForHistory(ownerId: String): Flow<List<Message>> =
        flowOf(messages)

    override suspend fun getOrCreateDailyThread(
        logDate: LocalDate,
        logDateZoneId: String,
        dayBoundaryMinutes: Int,
        ownerId: String
    ): DailyThread = error("Not used")

    override suspend fun getMessagesByDailyThreadId(dailyThreadId: String): List<Message> =
        emptyList()

    override fun observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>> =
        flowOf(emptyList())

    override fun observeMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): Flow<List<Message>> = flowOf(messages.filter { it.logDate == logDate })

    override suspend fun getMessagesByLogDateRange(
        start: LocalDate,
        endInclusive: LocalDate,
        ownerId: String
    ): List<Message> = messages.filter { it.logDate in start..endInclusive }
}

private class FakeTagRepositoryForGeneration(
    private val taggedDates: Set<LocalDate> = emptySet()
) : TagRepository {
    var requestedCandidateStart: LocalDate? = null
        private set
    var requestedCandidateLimit: Int? = null
        private set
    val savedTags = mutableListOf<GeneratedTag>()

    override suspend fun saveGeneratedTags(tags: List<GeneratedTag>, ownerId: String) {
        savedTags += tags
    }

    override suspend fun getTagNamesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<String> = if (logDate in taggedDates) listOf("#既存") else emptyList()

    override suspend fun getExistingTagCandidates(
        startLogDate: LocalDate,
        endLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<ExistingTagCandidate> {
        requestedCandidateStart = startLogDate
        requestedCandidateLimit = limit
        return emptyList()
    }
}

private class FakeTagGenerationRepository : TagGenerationRepository {
    var requestCount = 0
        private set

    override suspend fun generateTags(
        dailyThreadId: String,
        logDate: LocalDate,
        messages: List<Message>,
        existingTags: List<ExistingTagCandidate>,
        promptProfileId: String
    ): Result<List<GeneratedTag>> {
        requestCount++
        return Result.success(
            listOf(
                GeneratedTag(
                    name = "#個人開発",
                    normalizedName = "個人開発",
                    messageIds = messages.map { it.id },
                    confidence = 0.9
                )
            )
        )
    }
}

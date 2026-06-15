package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GenerateDailySummaryUseCaseTest {
    @Test
    fun generatePreviousDayIfNeeded_doesNotGenerateBeforeBoundary() = runBlocking {
        val summaryRepository = FakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = FakeMessageRepository(),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousDayIfNeeded(
            now = Instant.parse("2026-04-26T18:59:00Z")
        )

        assertNull(actual)
        assertEquals(emptyList<Summary>(), summaryRepository.savedSummaries)
    }

    @Test
    fun generatePreviousDayIfNeeded_generatesPreviousDayAtBoundary() = runBlocking {
        val summaryRepository = FakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = FakeMessageRepository(
                messagesByLogDate = mapOf(
                    LocalDate.parse("2026-04-26") to listOf(createMessage())
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousDayIfNeeded(
            now = Instant.parse("2026-04-26T19:00:00Z")
        )

        assertEquals(LocalDate.parse("2026-04-26"), actual?.periodStartLogDate)
        assertEquals(SummaryType.DAILY, actual?.summaryType)
        assertEquals(1, summaryRepository.savedSummaries.size)
    }

    @Test
    fun generatePreviousDayIfNeeded_doesNotGenerateWhenNoMessages() = runBlocking {
        val summaryRepository = FakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = FakeMessageRepository(),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousDayIfNeeded(
            now = Instant.parse("2026-04-26T19:00:00Z")
        )

        assertNull(actual)
        assertEquals(emptyList<Summary>(), summaryRepository.savedSummaries)
    }

    @Test
    fun generatePreviousDayIfNeeded_doesNotGenerateWhenSummaryAlreadyExists() = runBlocking {
        val existingSummary = createSummary()
        val summaryRepository = FakeSummaryRepository(
            existingSummaries = listOf(existingSummary)
        )
        val useCase = createUseCase(
            messageRepository = FakeMessageRepository(
                messagesByLogDate = mapOf(
                    LocalDate.parse("2026-04-26") to listOf(createMessage())
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousDayIfNeeded(
            now = Instant.parse("2026-04-26T19:00:00Z")
        )

        assertNull(actual)
        assertEquals(emptyList<Summary>(), summaryRepository.savedSummaries)
    }

    @Test
    fun generateRecentMissingSummaries_generatesMissingSummariesForLastFiveCompletedDays() = runBlocking {
        val summaryRepository = FakeSummaryRepository(
            existingSummaries = listOf(
                createSummary(
                    id = "summary-existing",
                    logDate = LocalDate.parse("2026-04-24")
                )
            )
        )
        val useCase = createUseCase(
            messageRepository = FakeMessageRepository(
                messagesByLogDate = mapOf(
                    LocalDate.parse("2026-04-26") to listOf(createMessage(id = "message-26")),
                    LocalDate.parse("2026-04-25") to listOf(createMessage(id = "message-25")),
                    LocalDate.parse("2026-04-24") to listOf(createMessage(id = "message-24")),
                    LocalDate.parse("2026-04-23") to listOf(createMessage(id = "message-23")),
                    LocalDate.parse("2026-04-22") to listOf(createMessage(id = "message-22")),
                    LocalDate.parse("2026-04-21") to listOf(createMessage(id = "message-21"))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generateRecentMissingSummaries(
            now = Instant.parse("2026-04-26T19:00:00Z")
        )

        assertEquals(
            listOf(
                LocalDate.parse("2026-04-26"),
                LocalDate.parse("2026-04-25"),
                LocalDate.parse("2026-04-23"),
                LocalDate.parse("2026-04-22")
            ),
            actual.map { it.periodStartLogDate }
        )
        assertEquals(4, summaryRepository.savedSummaries.size)
    }

    @Test
    fun generateRecentMissingSummaries_usesPreviousCompletedLogDateBeforeBoundary() = runBlocking {
        val summaryRepository = FakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = FakeMessageRepository(
                messagesByLogDate = mapOf(
                    LocalDate.parse("2026-04-25") to listOf(createMessage(id = "message-25")),
                    LocalDate.parse("2026-04-26") to listOf(createMessage(id = "message-26"))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generateRecentMissingSummaries(
            limitDays = 1,
            now = Instant.parse("2026-04-26T18:59:00Z")
        )

        assertEquals(listOf(LocalDate.parse("2026-04-25")), actual.map { it.periodStartLogDate })
    }

    private fun createUseCase(
        messageRepository: MessageRepository,
        summaryRepository: SummaryRepository
    ): GenerateDailySummaryUseCase = GenerateDailySummaryUseCase(
        messageRepository = messageRepository,
        summaryRepository = summaryRepository,
        idProvider = { "summary-generated" },
        nowProvider = { Instant.parse("2026-04-26T19:00:00Z") }
    )

    private fun createMessage(id: String = "message-1"): Message = Message(
        id = id,
        dailyThreadId = "daily-thread-1",
        logDate = LocalDate.parse("2026-04-26"),
        role = MessageRole.USER,
        text = "Frappuccino was good",
        replyRequested = true,
        source = Source.ANDROID,
        createdAt = Instant.parse("2026-04-26T13:30:00Z"),
        updatedAt = Instant.parse("2026-04-26T13:30:00Z")
    )

    private fun createSummary(
        id: String = "summary-existing",
        logDate: LocalDate = LocalDate.parse("2026-04-26")
    ): Summary = Summary(
        id = id,
        summaryType = SummaryType.DAILY,
        periodStartLogDate = logDate,
        periodEndLogDate = logDate,
        body = "Existing summary",
        aiComment = null,
        promptProfileId = "summary-friendly-default",
        generatedAt = Instant.parse("2026-04-26T19:00:00Z"),
        createdAt = Instant.parse("2026-04-26T19:00:00Z"),
        updatedAt = Instant.parse("2026-04-26T19:00:00Z")
    )
}

private class FakeMessageRepository(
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

private class FakeSummaryRepository(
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
        existingSummaries.filter { it.summaryType == summaryType }
    )
}

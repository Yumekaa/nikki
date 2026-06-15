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

class GenerateMonthlySummaryUseCaseTest {
    @Test
    fun generatePreviousMonthIfNeeded_doesNotGenerateJustBeforeMonthBoundary() = runBlocking {
        val summaryRepository = MonthlyFakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = MonthlyFakeMessageRepository(
                messagesByLogDateRange = mapOf(
                    MonthlySummaryRange(
                        start = LocalDate.parse("2026-05-01"),
                        endInclusive = LocalDate.parse("2026-05-31")
                    ) to listOf(createMessage(logDate = LocalDate.parse("2026-05-31")))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousMonthIfNeeded(
            now = Instant.parse("2026-05-31T18:59:00Z")
        )

        assertNull(actual)
        assertEquals(emptyList<Summary>(), summaryRepository.savedSummaries)
    }

    @Test
    fun generatePreviousMonthIfNeeded_generatesPreviousMonthAtMonthBoundary() = runBlocking {
        val summaryRepository = MonthlyFakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = MonthlyFakeMessageRepository(
                messagesByLogDateRange = mapOf(
                    MonthlySummaryRange(
                        start = LocalDate.parse("2026-05-01"),
                        endInclusive = LocalDate.parse("2026-05-31")
                    ) to listOf(createMessage(logDate = LocalDate.parse("2026-05-31")))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousMonthIfNeeded(
            now = Instant.parse("2026-05-31T19:00:00Z")
        )

        assertEquals(SummaryType.MONTHLY, actual?.summaryType)
        assertEquals(LocalDate.parse("2026-05-01"), actual?.periodStartLogDate)
        assertEquals(LocalDate.parse("2026-05-31"), actual?.periodEndLogDate)
        assertEquals(1, summaryRepository.savedSummaries.size)
    }

    @Test
    fun generatePreviousMonthIfNeeded_generatesSamePreviousMonthAfterFirstDay() = runBlocking {
        val summaryRepository = MonthlyFakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = MonthlyFakeMessageRepository(
                messagesByLogDateRange = mapOf(
                    MonthlySummaryRange(
                        start = LocalDate.parse("2026-05-01"),
                        endInclusive = LocalDate.parse("2026-05-31")
                    ) to listOf(createMessage(logDate = LocalDate.parse("2026-05-12")))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousMonthIfNeeded(
            now = Instant.parse("2026-06-02T00:00:00Z")
        )

        assertEquals(LocalDate.parse("2026-05-01"), actual?.periodStartLogDate)
        assertEquals(LocalDate.parse("2026-05-31"), actual?.periodEndLogDate)
    }

    @Test
    fun generatePreviousMonthIfNeeded_handlesLeapYearFebruaryEnd() = runBlocking {
        val summaryRepository = MonthlyFakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = MonthlyFakeMessageRepository(
                messagesByLogDateRange = mapOf(
                    MonthlySummaryRange(
                        start = LocalDate.parse("2024-02-01"),
                        endInclusive = LocalDate.parse("2024-02-29")
                    ) to listOf(createMessage(logDate = LocalDate.parse("2024-02-29")))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousMonthIfNeeded(
            now = Instant.parse("2024-02-29T19:00:00Z")
        )

        assertEquals(LocalDate.parse("2024-02-01"), actual?.periodStartLogDate)
        assertEquals(LocalDate.parse("2024-02-29"), actual?.periodEndLogDate)
    }

    @Test
    fun generatePreviousMonthIfNeeded_doesNotGenerateWhenNoMessages() = runBlocking {
        val summaryRepository = MonthlyFakeSummaryRepository()
        val useCase = createUseCase(
            messageRepository = MonthlyFakeMessageRepository(),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousMonthIfNeeded(
            now = Instant.parse("2026-05-31T19:00:00Z")
        )

        assertNull(actual)
        assertEquals(emptyList<Summary>(), summaryRepository.savedSummaries)
    }

    @Test
    fun generatePreviousMonthIfNeeded_doesNotGenerateWhenSummaryAlreadyExists() = runBlocking {
        val existingSummary = createSummary()
        val summaryRepository = MonthlyFakeSummaryRepository(
            existingSummaries = listOf(existingSummary)
        )
        val useCase = createUseCase(
            messageRepository = MonthlyFakeMessageRepository(
                messagesByLogDateRange = mapOf(
                    MonthlySummaryRange(
                        start = LocalDate.parse("2026-05-01"),
                        endInclusive = LocalDate.parse("2026-05-31")
                    ) to listOf(createMessage(logDate = LocalDate.parse("2026-05-12")))
                )
            ),
            summaryRepository = summaryRepository
        )

        val actual = useCase.generatePreviousMonthIfNeeded(
            now = Instant.parse("2026-05-31T19:00:00Z")
        )

        assertNull(actual)
        assertEquals(emptyList<Summary>(), summaryRepository.savedSummaries)
    }

    private fun createUseCase(
        messageRepository: MessageRepository,
        summaryRepository: SummaryRepository
    ): GenerateMonthlySummaryUseCase = GenerateMonthlySummaryUseCase(
        messageRepository = messageRepository,
        summaryRepository = summaryRepository,
        idProvider = { "summary-generated" },
        nowProvider = { Instant.parse("2026-05-31T19:00:00Z") }
    )

    private fun createMessage(logDate: LocalDate): Message = Message(
        id = "message-$logDate",
        dailyThreadId = "daily-thread-$logDate",
        logDate = logDate,
        role = MessageRole.USER,
        text = "A small event on $logDate",
        replyRequested = true,
        source = Source.ANDROID,
        createdAt = Instant.parse("2026-05-31T13:30:00Z"),
        updatedAt = Instant.parse("2026-05-31T13:30:00Z")
    )

    private fun createSummary(): Summary = Summary(
        id = "summary-existing",
        summaryType = SummaryType.MONTHLY,
        periodStartLogDate = LocalDate.parse("2026-05-01"),
        periodEndLogDate = LocalDate.parse("2026-05-31"),
        body = "Existing monthly summary",
        aiComment = null,
        promptProfileId = "summary-friendly-default",
        generatedAt = Instant.parse("2026-05-31T19:00:00Z"),
        createdAt = Instant.parse("2026-05-31T19:00:00Z"),
        updatedAt = Instant.parse("2026-05-31T19:00:00Z")
    )
}

private data class MonthlySummaryRange(
    val start: LocalDate,
    val endInclusive: LocalDate
)

private class MonthlyFakeMessageRepository(
    private val messagesByLogDateRange: Map<MonthlySummaryRange, List<Message>> = emptyMap()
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
    ): List<Message> = throw UnsupportedOperationException()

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
    ): List<Message> = messagesByLogDateRange[MonthlySummaryRange(start, endInclusive)].orEmpty()
}

private class MonthlyFakeSummaryRepository(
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
    ): List<Summary> = existingSummaries.filter {
        it.summaryType == summaryType &&
            it.periodStartLogDate == periodStartLogDate &&
            it.periodEndLogDate == periodEndLogDate
    }

    override suspend fun getRecentSummariesByType(
        summaryType: String,
        beforeLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<Summary> = existingSummaries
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

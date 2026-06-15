package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildChatContextUseCaseTest {
    @Test
    fun build_collectsRecentSummariesAndFrequentTags() = runBlocking {
        val summaryRepository = FakeSummaryRepositoryForChatContext(
            summaries = listOf(
                createSummary("daily-1", SummaryType.DAILY, "2026-04-25"),
                createSummary("daily-2", SummaryType.DAILY, "2026-04-24"),
                createSummary("daily-3", SummaryType.DAILY, "2026-04-23"),
                createSummary("daily-4", SummaryType.DAILY, "2026-04-22"),
                createSummary("weekly-1", SummaryType.WEEKLY, "2026-04-20", "2026-04-26")
            )
        )
        val tagRepository = FakeTagRepositoryForChatContext(
            candidates = listOf(
                ExistingTagCandidate(
                    name = "#個人開発",
                    normalizedName = "個人開発",
                    usageCount = 8,
                    lastUsedLogDate = LocalDate.parse("2026-04-25")
                )
            )
        )
        val useCase = BuildChatContextUseCase(
            summaryRepository = summaryRepository,
            tagRepository = tagRepository
        )

        val actual = useCase.build(LocalDate.parse("2026-04-27"))

        assertEquals(3, actual.recentDailySummaries.size)
        assertEquals(LocalDate.parse("2026-04-25"), actual.recentDailySummaries.first().periodStartDate)
        assertEquals(1, actual.recentWeeklySummaries.size)
        assertEquals("#個人開発", actual.frequentTags.single().name)
        assertEquals(LocalDate.parse("2026-04-13"), tagRepository.requestedStartLogDate)
        assertEquals(LocalDate.parse("2026-04-26"), tagRepository.requestedEndLogDate)
    }

    private fun createSummary(
        id: String,
        summaryType: String,
        startDate: String,
        endDate: String = startDate
    ): Summary = Summary(
        id = id,
        summaryType = summaryType,
        periodStartLogDate = LocalDate.parse(startDate),
        periodEndLogDate = LocalDate.parse(endDate),
        body = "body-$id",
        aiComment = "comment-$id",
        promptProfileId = "summary-friendly-default",
        generatedAt = Instant.parse("2026-04-27T00:00:00Z"),
        createdAt = Instant.parse("2026-04-27T00:00:00Z"),
        updatedAt = Instant.parse("2026-04-27T00:00:00Z")
    )
}

private class FakeSummaryRepositoryForChatContext(
    private val summaries: List<Summary>
) : SummaryRepository {
    override suspend fun saveSummary(summary: Summary): Summary = summary

    override suspend fun getSummariesByPeriod(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        ownerId: String
    ): List<Summary> = summaries.filter {
        it.summaryType == summaryType &&
            it.periodStartLogDate == periodStartLogDate &&
            it.periodEndLogDate == periodEndLogDate
    }

    override suspend fun getRecentSummariesByType(
        summaryType: String,
        beforeLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<Summary> = summaries
        .filter { it.summaryType == summaryType && it.periodEndLogDate < beforeLogDate }
        .sortedByDescending { it.periodEndLogDate }
        .take(limit)

    override fun observeSummariesByType(
        summaryType: String,
        ownerId: String
    ): Flow<List<Summary>> = flowOf(summaries.filter { it.summaryType == summaryType })
}

private class FakeTagRepositoryForChatContext(
    private val candidates: List<ExistingTagCandidate>
) : TagRepository {
    var requestedStartLogDate: LocalDate? = null
        private set
    var requestedEndLogDate: LocalDate? = null
        private set

    override suspend fun saveGeneratedTags(
        tags: List<GeneratedTag>,
        ownerId: String
    ) = Unit

    override suspend fun getTagNamesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<String> = emptyList()

    override suspend fun getExistingTagCandidates(
        startLogDate: LocalDate,
        endLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<ExistingTagCandidate> {
        requestedStartLogDate = startLogDate
        requestedEndLogDate = endLogDate
        return candidates.take(limit)
    }
}

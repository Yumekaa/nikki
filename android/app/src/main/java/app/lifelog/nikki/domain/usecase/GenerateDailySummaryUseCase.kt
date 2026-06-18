package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.AiGeneratedSummary
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryMetric
import app.lifelog.nikki.domain.model.SummarySection
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.SummaryGenerationRepository
import app.lifelog.nikki.domain.repository.SummaryGenerationTag
import app.lifelog.nikki.domain.repository.SummaryMetricRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.repository.SummarySectionRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

class GenerateDailySummaryUseCase(
    private val messageRepository: MessageRepository,
    private val summaryRepository: SummaryRepository,
    private val summaryGenerationRepository: SummaryGenerationRepository? = null,
    private val summaryMetricRepository: SummaryMetricRepository? = null,
    private val summarySectionRepository: SummarySectionRepository? = null,
    private val tagRepository: TagRepository? = null,
    private val zoneId: ZoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID),
    private val idProvider: () -> String = { UUID.randomUUID().toString() },
    private val nowProvider: () -> Instant = { Instant.now() }
) {
    suspend fun generatePreviousDayIfNeeded(now: Instant = nowProvider()): Summary? {
        val targetLogDate = previousDayTargetLogDate(now) ?: return null

        return generateForLogDateIfNeeded(
            targetLogDate = targetLogDate,
            generatedAt = now
        )
    }

    suspend fun generateRecentMissingSummaries(
        limitDays: Int = DEFAULT_RECENT_MISSING_LIMIT_DAYS,
        now: Instant = nowProvider()
    ): List<Summary> {
        return getRecentCompletedLogDates(
            limitDays = limitDays,
            now = now
        )
            .mapNotNull { targetLogDate ->
                generateForLogDateIfNeeded(
                    targetLogDate = targetLogDate,
                    generatedAt = now
                )
            }
    }

    fun getRecentCompletedLogDates(
        limitDays: Int = DEFAULT_RECENT_MISSING_LIMIT_DAYS,
        now: Instant = nowProvider()
    ): List<LocalDate> {
        val latestCompletedLogDate = latestCompletedLogDate(now)

        return (0 until limitDays)
            .map { latestCompletedLogDate.minusDays(it.toLong()) }
    }

    suspend fun generateForLogDateIfNeeded(
        targetLogDate: LocalDate,
        generatedAt: Instant = nowProvider()
    ): Summary? {
        if (summaryRepository.getSummariesByPeriod(
                summaryType = SummaryType.DAILY,
                periodStartLogDate = targetLogDate,
                periodEndLogDate = targetLogDate
            ).isNotEmpty()
        ) {
            return null
        }

        val messages = messageRepository.getMessagesByLogDate(targetLogDate)

        if (messages.isEmpty()) {
            return null
        }

        val aiSummary = requestAiSummaryIfConfigured(
            targetLogDate = targetLogDate,
            messages = messages
        )
        val summary = if (aiSummary == null) {
            Summary(
                id = idProvider(),
                summaryType = SummaryType.DAILY,
                periodStartLogDate = targetLogDate,
                periodEndLogDate = targetLogDate,
                body = createLocalDailySummaryBody(messages),
                aiComment = "この日のログをまとめました。",
                promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
                generatedAt = generatedAt,
                createdAt = generatedAt,
                updatedAt = generatedAt
            )
        } else {
            aiSummary.toSummary(
                summaryType = SummaryType.DAILY,
                periodStartLogDate = targetLogDate,
                periodEndLogDate = targetLogDate
            )
        }

        val savedSummary = summaryRepository.saveSummary(summary)
        if (aiSummary != null) {
            saveGeneratedSummaryDetails(savedSummary, aiSummary)
        }

        return savedSummary
    }

    private suspend fun requestAiSummaryIfConfigured(
        targetLogDate: LocalDate,
        messages: List<Message>
    ): AiGeneratedSummary? {
        val generationRepository = summaryGenerationRepository ?: return null
        val previousSummaries = summaryRepository.getRecentSummariesByType(
            summaryType = SummaryType.DAILY,
            beforeLogDate = targetLogDate,
            limit = 1
        )

        return generationRepository.generateSummary(
            summaryType = SummaryType.DAILY,
            periodStartLogDate = targetLogDate,
            periodEndLogDate = targetLogDate,
            messages = messages,
            tags = tagRepository
                ?.getTagNamesByLogDate(targetLogDate)
                .orEmpty()
                .map { SummaryGenerationTag(name = it) },
            previousSummaries = previousSummaries,
            promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT
        ).getOrThrow()
    }

    private fun AiGeneratedSummary.toSummary(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate
    ): Summary = Summary(
        id = idProvider(),
        summaryType = summaryType,
        periodStartLogDate = periodStartLogDate,
        periodEndLogDate = periodEndLogDate,
        body = listOf(title, body).filter { it.isNotBlank() }.joinToString("\n\n"),
        aiComment = aiComment,
        promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
        generatedAt = generatedAt,
        createdAt = generatedAt,
        updatedAt = generatedAt
    )

    private suspend fun saveGeneratedSummaryDetails(
        summary: Summary,
        aiSummary: AiGeneratedSummary
    ) {
        summaryMetricRepository?.saveSummaryMetrics(
            aiSummary.metrics.map { metric ->
                SummaryMetric(
                    id = idProvider(),
                    summaryId = summary.id,
                    metricType = metric.metricType,
                    label = metric.label,
                    value = metric.value,
                    createdAt = summary.generatedAt
                )
            }
        )
        summarySectionRepository?.saveSummarySections(
            aiSummary.sections.map { section ->
                SummarySection(
                    id = idProvider(),
                    summaryId = summary.id,
                    sectionType = section.sectionType,
                    title = section.title,
                    body = section.body,
                    sourceMessageIds = section.sourceMessageIds,
                    rank = section.rank,
                    createdAt = summary.generatedAt
                )
            }
        )
    }

    private fun previousDayTargetLogDate(now: Instant): LocalDate? {
        val localNow = ZonedDateTime.ofInstant(now, zoneId)
        val boundaryHour = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES / MINUTES_PER_HOUR
        val boundaryMinute = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES % MINUTES_PER_HOUR
        val todayBoundary = localNow.toLocalDate().atTime(boundaryHour, boundaryMinute).atZone(zoneId)

        return if (localNow.isBefore(todayBoundary)) {
            null
        } else {
            localNow.toLocalDate().minusDays(1)
        }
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

    private fun createLocalDailySummaryBody(messages: List<Message>): String {
        val userTexts = messages
            .filter { it.text.isNotBlank() }
            .joinToString(separator = "\n") { "- ${it.text}" }

        return "この日のログ:\n$userTexts"
    }

    private companion object {
        const val MINUTES_PER_HOUR = 60
        const val DEFAULT_RECENT_MISSING_LIMIT_DAYS = 5
    }
}

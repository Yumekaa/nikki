package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.AiGeneratedSummary
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MetricType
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
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import java.util.UUID

class GenerateWeeklySummaryUseCase(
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
    suspend fun generatePreviousWeekIfNeeded(now: Instant = nowProvider()): Summary? {
        val targetPeriod = previousWeekTargetPeriod(now)

        return generateForPeriodIfNeeded(targetPeriod, now)
    }

    suspend fun generateRecentMissingWeeks(
        limitWeeks: Int = DEFAULT_RECENT_MISSING_LIMIT_WEEKS,
        now: Instant = nowProvider()
    ): List<Summary> {
        val firstTargetPeriod = previousWeekTargetPeriod(now)

        return (0 until limitWeeks).mapNotNull { index ->
            val end = firstTargetPeriod.endInclusive.minusWeeks(index.toLong())
            generateForPeriodIfNeeded(
                targetPeriod = SummaryPeriod(
                    start = end.minusDays(DAYS_PER_WEEK - 1),
                    endInclusive = end
                ),
                now = now
            )
        }
    }

    private suspend fun generateForPeriodIfNeeded(
        targetPeriod: SummaryPeriod,
        now: Instant
    ): Summary? {

        if (summaryRepository.getSummariesByPeriod(
                summaryType = SummaryType.WEEKLY,
                periodStartLogDate = targetPeriod.start,
                periodEndLogDate = targetPeriod.endInclusive
            ).isNotEmpty()
        ) {
            return null
        }

        val messages = messageRepository.getMessagesByLogDateRange(
            start = targetPeriod.start,
            endInclusive = targetPeriod.endInclusive
        )

        if (messages.isEmpty()) {
            return null
        }

        val generatedAt = now
        val aiSummary = requestAiSummaryIfConfigured(targetPeriod, messages)
        val summary = if (aiSummary == null) {
            Summary(
                id = idProvider(),
                summaryType = SummaryType.WEEKLY,
                periodStartLogDate = targetPeriod.start,
                periodEndLogDate = targetPeriod.endInclusive,
                aiComment = "この週のログをまとめました。",
                promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
                generatedAt = generatedAt,
                createdAt = generatedAt,
                updatedAt = generatedAt
            )
        } else {
            aiSummary.toSummary(
                summaryType = SummaryType.WEEKLY,
                periodStartLogDate = targetPeriod.start,
                periodEndLogDate = targetPeriod.endInclusive
            )
        }

        val savedSummary = summaryRepository.saveSummary(summary)
        val tagCountMetrics = buildTagCountMetrics(
            summary = savedSummary,
            targetPeriod = targetPeriod
        )
        if (aiSummary != null) {
            saveGeneratedSummaryDetails(savedSummary, aiSummary, tagCountMetrics)
        } else if (tagCountMetrics.isNotEmpty()) {
            summaryMetricRepository?.saveSummaryMetrics(tagCountMetrics)
        }

        return savedSummary
    }

    private suspend fun requestAiSummaryIfConfigured(
        targetPeriod: SummaryPeriod,
        messages: List<Message>
    ): AiGeneratedSummary? {
        val generationRepository = summaryGenerationRepository ?: return null
        val previousSummaries = summaryRepository.getRecentSummariesByType(
            summaryType = SummaryType.WEEKLY,
            beforeLogDate = targetPeriod.start,
            limit = 2
        )
        val tags = targetPeriod.logDates().flatMap { logDate ->
            tagRepository?.getTagNamesByLogDate(logDate).orEmpty()
        }.distinct().map { SummaryGenerationTag(name = it) }

        return generationRepository.generateSummary(
            summaryType = SummaryType.WEEKLY,
            periodStartLogDate = targetPeriod.start,
            periodEndLogDate = targetPeriod.endInclusive,
            messages = messages,
            tags = tags,
            previousSummaries = previousSummaries,
            promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT
        ).getOrThrow()
    }

    private fun previousWeekTargetPeriod(now: Instant): SummaryPeriod {
        val currentLogDate = currentLogDate(now)
        val targetEnd = currentLogDate.with(TemporalAdjusters.previous(DayOfWeek.SUNDAY))

        return SummaryPeriod(
            start = targetEnd.minusDays(DAYS_PER_WEEK - 1),
            endInclusive = targetEnd
        )
    }

    private fun currentLogDate(now: Instant): LocalDate {
        val localNow = ZonedDateTime.ofInstant(now, zoneId)
        val boundaryHour = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES / MINUTES_PER_HOUR
        val boundaryMinute = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES % MINUTES_PER_HOUR
        val todayBoundary = localNow.toLocalDate().atTime(boundaryHour, boundaryMinute).atZone(zoneId)

        return if (localNow.isBefore(todayBoundary)) {
            localNow.toLocalDate().minusDays(1)
        } else {
            localNow.toLocalDate()
        }
    }

    private data class SummaryPeriod(
        val start: LocalDate,
        val endInclusive: LocalDate
    ) {
        fun logDates(): List<LocalDate> {
            val days = java.time.temporal.ChronoUnit.DAYS.between(start, endInclusive).toInt()

            return (0..days).map { start.plusDays(it.toLong()) }
        }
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
        aiComment = aiComment,
        promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
        generatedAt = generatedAt,
        createdAt = generatedAt,
        updatedAt = generatedAt
    )

    private suspend fun saveGeneratedSummaryDetails(
        summary: Summary,
        aiSummary: AiGeneratedSummary,
        tagCountMetrics: List<SummaryMetric>
    ) {
        summaryMetricRepository?.saveSummaryMetrics(
            aiSummary.metrics
                .filterNot { it.metricType == MetricType.TAG_COUNT }
                .map { metric ->
                    SummaryMetric(
                        id = idProvider(),
                        summaryId = summary.id,
                        metricType = metric.metricType,
                        label = metric.label,
                        value = metric.value,
                        createdAt = summary.generatedAt
                    )
                } + tagCountMetrics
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

    private suspend fun buildTagCountMetrics(
        summary: Summary,
        targetPeriod: SummaryPeriod
    ): List<SummaryMetric> =
        tagRepository?.getExistingTagCandidates(
            startLogDate = targetPeriod.start,
            endLogDate = targetPeriod.endInclusive,
            limit = TAG_COUNT_METRIC_LIMIT
        ).orEmpty().map { tag ->
                SummaryMetric(
                    id = idProvider(),
                    summaryId = summary.id,
                    metricType = MetricType.TAG_COUNT,
                    label = tag.name,
                    value = tag.usageCount.toDouble(),
                    createdAt = summary.generatedAt
                )
            }

    private companion object {
        const val MINUTES_PER_HOUR = 60
        const val DAYS_PER_WEEK = 7L
        const val DEFAULT_RECENT_MISSING_LIMIT_WEEKS = 4
        const val TAG_COUNT_METRIC_LIMIT = 5
    }
}

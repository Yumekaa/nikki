package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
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
    private val zoneId: ZoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID),
    private val idProvider: () -> String = { UUID.randomUUID().toString() },
    private val nowProvider: () -> Instant = { Instant.now() }
) {
    suspend fun generatePreviousWeekIfNeeded(now: Instant = nowProvider()): Summary? {
        val targetPeriod = previousWeekTargetPeriod(now)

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
        val summary = Summary(
            id = idProvider(),
            summaryType = SummaryType.WEEKLY,
            periodStartLogDate = targetPeriod.start,
            periodEndLogDate = targetPeriod.endInclusive,
            body = createLocalWeeklySummaryBody(messages),
            aiComment = "この週のログをまとめました。",
            promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
            generatedAt = generatedAt,
            createdAt = generatedAt,
            updatedAt = generatedAt
        )

        return summaryRepository.saveSummary(summary)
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

    private fun createLocalWeeklySummaryBody(messages: List<Message>): String {
        val userTexts = messages
            .filter { it.text.isNotBlank() }
            .joinToString(separator = "\n") { "- ${it.logDate}: ${it.text}" }

        return "この週のログ:\n$userTexts"
    }

    private data class SummaryPeriod(
        val start: LocalDate,
        val endInclusive: LocalDate
    )

    private companion object {
        const val MINUTES_PER_HOUR = 60
        const val DAYS_PER_WEEK = 7L
    }
}

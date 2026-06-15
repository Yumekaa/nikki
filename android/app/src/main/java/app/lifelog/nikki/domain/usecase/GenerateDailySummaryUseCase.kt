package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

class GenerateDailySummaryUseCase(
    private val messageRepository: MessageRepository,
    private val summaryRepository: SummaryRepository,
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

        val summary = Summary(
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

        return summaryRepository.saveSummary(summary)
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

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

class GenerateMonthlySummaryUseCase(
    private val messageRepository: MessageRepository,
    private val summaryRepository: SummaryRepository,
    private val zoneId: ZoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID),
    private val idProvider: () -> String = { UUID.randomUUID().toString() },
    private val nowProvider: () -> Instant = { Instant.now() }
) {
    suspend fun generatePreviousMonthIfNeeded(now: Instant = nowProvider()): Summary? {
        val targetPeriod = previousMonthTargetPeriod(now)

        if (summaryRepository.getSummariesByPeriod(
                summaryType = SummaryType.MONTHLY,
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
            summaryType = SummaryType.MONTHLY,
            periodStartLogDate = targetPeriod.start,
            periodEndLogDate = targetPeriod.endInclusive,
            body = createLocalMonthlySummaryBody(messages),
            aiComment = "この月のログをまとめました。",
            promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
            generatedAt = generatedAt,
            createdAt = generatedAt,
            updatedAt = generatedAt
        )

        return summaryRepository.saveSummary(summary)
    }

    private fun previousMonthTargetPeriod(now: Instant): SummaryPeriod {
        val currentLogDate = currentLogDate(now)
        val previousMonthDate = currentLogDate.withDayOfMonth(1).minusMonths(1)
        val start = previousMonthDate.withDayOfMonth(1)

        return SummaryPeriod(
            start = start,
            endInclusive = start.plusMonths(1).minusDays(1)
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

    private fun createLocalMonthlySummaryBody(messages: List<Message>): String {
        val userTexts = messages
            .filter { it.text.isNotBlank() }
            .joinToString(separator = "\n") { "- ${it.logDate}: ${it.text}" }

        return "この月のログ:\n$userTexts"
    }

    private data class SummaryPeriod(
        val start: LocalDate,
        val endInclusive: LocalDate
    )

    private companion object {
        const val MINUTES_PER_HOUR = 60
    }
}

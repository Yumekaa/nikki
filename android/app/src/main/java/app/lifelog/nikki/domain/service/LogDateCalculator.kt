package app.lifelog.nikki.domain.service

import app.lifelog.nikki.domain.model.LogDateDefaults
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object LogDateCalculator {
    private const val MINUTES_PER_DAY = 24 * 60

    fun calculateLogDate(
        createdAt: Instant,
        zoneId: ZoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID),
        dayBoundaryMinutes: Int = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
    ): LocalDate {
        require(dayBoundaryMinutes in 0 until MINUTES_PER_DAY) {
            "dayBoundaryMinutes must be between 0 and ${MINUTES_PER_DAY - 1}."
        }

        val localDateTime = createdAt.atZone(zoneId).toLocalDateTime()
        val dayBoundary = LocalTime.MIDNIGHT.plusMinutes(dayBoundaryMinutes.toLong())

        return if (localDateTime.toLocalTime().isBefore(dayBoundary)) {
            localDateTime.toLocalDate().minusDays(1)
        } else {
            localDateTime.toLocalDate()
        }
    }
}

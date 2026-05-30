package app.lifelog.nikki.domain.service

import app.lifelog.nikki.domain.model.LogDateDefaults
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LogDateCalculatorTest {
    private val tokyoZoneId: ZoneId = ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID)

    @Test
    fun calculateLogDate_returnsPreviousDate_beforeTokyoDayBoundary() {
        val logDate = LogDateCalculator.calculateLogDate(
            createdAt = Instant.parse("2026-04-26T18:59:00Z"),
            zoneId = tokyoZoneId,
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
        )

        assertEquals(LocalDate.parse("2026-04-26"), logDate)
    }

    @Test
    fun calculateLogDate_returnsCurrentDate_atTokyoDayBoundary() {
        val logDate = LogDateCalculator.calculateLogDate(
            createdAt = Instant.parse("2026-04-26T19:00:00Z"),
            zoneId = tokyoZoneId,
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
        )

        assertEquals(LocalDate.parse("2026-04-27"), logDate)
    }

    @Test
    fun calculateLogDate_usesProvidedZoneId() {
        val logDate = LogDateCalculator.calculateLogDate(
            createdAt = Instant.parse("2026-04-27T10:59:00Z"),
            zoneId = ZoneId.of("America/Los_Angeles"),
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
        )

        assertEquals(LocalDate.parse("2026-04-26"), logDate)
    }

    @Test
    fun calculateLogDate_usesProvidedDayBoundaryMinutes() {
        val logDate = LogDateCalculator.calculateLogDate(
            createdAt = Instant.parse("2026-04-26T20:30:00Z"),
            zoneId = tokyoZoneId,
            dayBoundaryMinutes = 360
        )

        assertEquals(LocalDate.parse("2026-04-26"), logDate)
    }

    @Test
    fun calculateLogDate_rejectsInvalidDayBoundaryMinutes() {
        assertThrows(IllegalArgumentException::class.java) {
            LogDateCalculator.calculateLogDate(
                createdAt = Instant.parse("2026-04-26T19:00:00Z"),
                zoneId = tokyoZoneId,
                dayBoundaryMinutes = 1440
            )
        }
    }
}

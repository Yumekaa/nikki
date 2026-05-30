package app.lifelog.nikki.domain.model

import java.time.Instant
import java.time.LocalDate

data class DailyThread(
    val id: String,
    val ownerId: String = OwnerDefaults.LOCAL_OWNER_ID,
    val logDate: LocalDate,
    val logDateZoneId: String = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
    val dayBoundaryMinutes: Int = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val syncStatus: String = SyncStatus.LOCAL_ONLY
)

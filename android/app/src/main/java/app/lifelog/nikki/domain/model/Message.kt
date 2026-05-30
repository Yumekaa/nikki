package app.lifelog.nikki.domain.model

import java.time.Instant
import java.time.LocalDate

data class Message(
    val id: String,
    val ownerId: String = OwnerDefaults.LOCAL_OWNER_ID,
    val dailyThreadId: String? = null,
    val logDate: LocalDate,
    val logDateZoneId: String = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
    val dayBoundaryMinutes: Int = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
    val role: String,
    val text: String,
    val replyRequested: Boolean,
    val source: String = Source.ANDROID,
    val occurredAt: Instant? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val syncStatus: String = SyncStatus.LOCAL_ONLY
)

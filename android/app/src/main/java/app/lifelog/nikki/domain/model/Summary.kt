package app.lifelog.nikki.domain.model

import java.time.Instant
import java.time.LocalDate

data class Summary(
    val id: String,
    val ownerId: String = OwnerDefaults.LOCAL_OWNER_ID,
    val summaryType: String,
    val periodStartLogDate: LocalDate,
    val periodEndLogDate: LocalDate,
    val body: String,
    val aiComment: String?,
    val promptProfileId: String,
    val generatedAt: Instant,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant? = null,
    val syncStatus: String = SyncStatus.LOCAL_ONLY
)

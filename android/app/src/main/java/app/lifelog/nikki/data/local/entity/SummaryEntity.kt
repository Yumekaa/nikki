package app.lifelog.nikki.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "summaries",
    indices = [
        Index(value = ["ownerId", "summaryType", "periodStartLogDate", "periodEndLogDate"])
    ]
)
data class SummaryEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val summaryType: String,
    val periodStartLogDate: String,
    val periodEndLogDate: String,
    val body: String,
    val aiComment: String?,
    val promptProfileId: String,
    val generatedAtEpochMillis: Long,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val deletedAtEpochMillis: Long?,
    val syncStatus: String
)

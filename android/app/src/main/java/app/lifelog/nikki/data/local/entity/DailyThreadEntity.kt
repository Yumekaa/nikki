package app.lifelog.nikki.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_threads",
    indices = [
        Index(
            value = ["ownerId", "logDate", "logDateZoneId", "dayBoundaryMinutes"],
            unique = true
        ),
        Index(value = ["ownerId", "logDate"])
    ]
)
data class DailyThreadEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val logDate: String,
    val logDateZoneId: String,
    val dayBoundaryMinutes: Int,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val deletedAtEpochMillis: Long?,
    val syncStatus: String
)

package app.lifelog.nikki.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = DailyThreadEntity::class,
            parentColumns = ["id"],
            childColumns = ["dailyThreadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["dailyThreadId"]),
        Index(value = ["dailyThreadId", "createdAtEpochMillis"]),
        Index(value = ["ownerId", "logDate", "createdAtEpochMillis"])
    ]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val dailyThreadId: String,
    val logDate: String,
    val logDateZoneId: String,
    val dayBoundaryMinutes: Int,
    val role: String,
    val text: String,
    val replyRequested: Boolean,
    val source: String,
    val occurredAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val deletedAtEpochMillis: Long?,
    val syncStatus: String
)

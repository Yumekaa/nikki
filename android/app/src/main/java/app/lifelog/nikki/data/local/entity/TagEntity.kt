package app.lifelog.nikki.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tags",
    indices = [
        Index(value = ["ownerId", "name"], unique = true)
    ]
)
data class TagEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val deletedAtEpochMillis: Long?,
    val syncStatus: String
)

package app.lifelog.nikki.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "summary_sections",
    foreignKeys = [
        ForeignKey(
            entity = SummaryEntity::class,
            parentColumns = ["id"],
            childColumns = ["summaryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["summaryId"]),
        Index(value = ["ownerId", "summaryId", "sectionType"])
    ]
)
data class SummarySectionEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val summaryId: String,
    val sectionType: String,
    val title: String,
    val body: String,
    val sourceMessageIds: String,
    val rank: Int,
    val createdAtEpochMillis: Long,
    val deletedAtEpochMillis: Long?
)

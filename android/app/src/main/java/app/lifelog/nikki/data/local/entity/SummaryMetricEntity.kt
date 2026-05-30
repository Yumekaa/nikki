package app.lifelog.nikki.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "summary_metrics",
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
        Index(value = ["ownerId", "summaryId", "metricType"])
    ]
)
data class SummaryMetricEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val summaryId: String,
    val metricType: String,
    val label: String,
    val value: Double,
    val createdAtEpochMillis: Long,
    val deletedAtEpochMillis: Long?
)

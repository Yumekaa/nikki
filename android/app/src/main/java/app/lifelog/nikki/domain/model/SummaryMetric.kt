package app.lifelog.nikki.domain.model

import java.time.Instant

data class SummaryMetric(
    val id: String,
    val ownerId: String = OwnerDefaults.LOCAL_OWNER_ID,
    val summaryId: String,
    val metricType: String,
    val label: String,
    val value: Double,
    val createdAt: Instant,
    val deletedAt: Instant? = null
)

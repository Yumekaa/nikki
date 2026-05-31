package app.lifelog.nikki.data.mapper

import app.lifelog.nikki.data.local.entity.SummaryMetricEntity
import app.lifelog.nikki.domain.model.SummaryMetric
import java.time.Instant

fun SummaryMetricEntity.toDomain(): SummaryMetric = SummaryMetric(
    id = id,
    ownerId = ownerId,
    summaryId = summaryId,
    metricType = metricType,
    label = label,
    value = value,
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    deletedAt = deletedAtEpochMillis?.let(Instant::ofEpochMilli)
)

fun SummaryMetric.toEntity(): SummaryMetricEntity = SummaryMetricEntity(
    id = id,
    ownerId = ownerId,
    summaryId = summaryId,
    metricType = metricType,
    label = label,
    value = value,
    createdAtEpochMillis = createdAt.toEpochMilli(),
    deletedAtEpochMillis = deletedAt?.toEpochMilli()
)

package app.lifelog.nikki.data.mapper

import app.lifelog.nikki.data.local.entity.SummarySectionEntity
import app.lifelog.nikki.domain.model.SummarySection
import java.time.Instant

fun SummarySectionEntity.toDomain(): SummarySection = SummarySection(
    id = id,
    ownerId = ownerId,
    summaryId = summaryId,
    sectionType = sectionType,
    title = title,
    body = body,
    sourceMessageIds = sourceMessageIds
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() },
    rank = rank,
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    deletedAt = deletedAtEpochMillis?.let(Instant::ofEpochMilli)
)

fun SummarySection.toEntity(): SummarySectionEntity = SummarySectionEntity(
    id = id,
    ownerId = ownerId,
    summaryId = summaryId,
    sectionType = sectionType,
    title = title,
    body = body,
    sourceMessageIds = sourceMessageIds.joinToString(separator = ","),
    rank = rank,
    createdAtEpochMillis = createdAt.toEpochMilli(),
    deletedAtEpochMillis = deletedAt?.toEpochMilli()
)

package app.lifelog.nikki.data.mapper

import app.lifelog.nikki.data.local.entity.SummaryEntity
import app.lifelog.nikki.domain.model.Summary
import java.time.Instant
import java.time.LocalDate

fun SummaryEntity.toDomain(): Summary = Summary(
    id = id,
    ownerId = ownerId,
    summaryType = summaryType,
    periodStartLogDate = LocalDate.parse(periodStartLogDate),
    periodEndLogDate = LocalDate.parse(periodEndLogDate),
    body = body,
    aiComment = aiComment,
    promptProfileId = promptProfileId,
    generatedAt = Instant.ofEpochMilli(generatedAtEpochMillis),
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    updatedAt = Instant.ofEpochMilli(updatedAtEpochMillis),
    deletedAt = deletedAtEpochMillis?.let(Instant::ofEpochMilli),
    syncStatus = syncStatus
)

fun Summary.toEntity(): SummaryEntity = SummaryEntity(
    id = id,
    ownerId = ownerId,
    summaryType = summaryType,
    periodStartLogDate = periodStartLogDate.toString(),
    periodEndLogDate = periodEndLogDate.toString(),
    body = body,
    aiComment = aiComment,
    promptProfileId = promptProfileId,
    generatedAtEpochMillis = generatedAt.toEpochMilli(),
    createdAtEpochMillis = createdAt.toEpochMilli(),
    updatedAtEpochMillis = updatedAt.toEpochMilli(),
    deletedAtEpochMillis = deletedAt?.toEpochMilli(),
    syncStatus = syncStatus
)

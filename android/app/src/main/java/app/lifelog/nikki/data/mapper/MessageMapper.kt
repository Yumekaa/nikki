package app.lifelog.nikki.data.mapper

import app.lifelog.nikki.data.local.entity.MessageEntity
import app.lifelog.nikki.domain.model.Message
import java.time.Instant
import java.time.LocalDate

fun MessageEntity.toDomain(): Message = Message(
    id = id,
    ownerId = ownerId,
    dailyThreadId = dailyThreadId,
    logDate = LocalDate.parse(logDate),
    logDateZoneId = logDateZoneId,
    dayBoundaryMinutes = dayBoundaryMinutes,
    role = role,
    text = text,
    replyRequested = replyRequested,
    source = source,
    occurredAt = occurredAtEpochMillis?.let(Instant::ofEpochMilli),
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    updatedAt = Instant.ofEpochMilli(updatedAtEpochMillis),
    deletedAt = deletedAtEpochMillis?.let(Instant::ofEpochMilli),
    syncStatus = syncStatus
)

fun Message.toEntity(dailyThreadId: String): MessageEntity = MessageEntity(
    id = id,
    ownerId = ownerId,
    dailyThreadId = dailyThreadId,
    logDate = logDate.toString(),
    logDateZoneId = logDateZoneId,
    dayBoundaryMinutes = dayBoundaryMinutes,
    role = role,
    text = text,
    replyRequested = replyRequested,
    source = source,
    occurredAtEpochMillis = occurredAt?.toEpochMilli(),
    createdAtEpochMillis = createdAt.toEpochMilli(),
    updatedAtEpochMillis = updatedAt.toEpochMilli(),
    deletedAtEpochMillis = deletedAt?.toEpochMilli(),
    syncStatus = syncStatus
)

package app.lifelog.nikki.data.mapper

import app.lifelog.nikki.data.local.entity.DailyThreadEntity
import app.lifelog.nikki.domain.model.DailyThread
import java.time.Instant
import java.time.LocalDate

fun DailyThreadEntity.toDomain(): DailyThread = DailyThread(
    id = id,
    ownerId = ownerId,
    logDate = LocalDate.parse(logDate),
    logDateZoneId = logDateZoneId,
    dayBoundaryMinutes = dayBoundaryMinutes,
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
    updatedAt = Instant.ofEpochMilli(updatedAtEpochMillis),
    deletedAt = deletedAtEpochMillis?.let(Instant::ofEpochMilli),
    syncStatus = syncStatus
)

fun DailyThread.toEntity(): DailyThreadEntity = DailyThreadEntity(
    id = id,
    ownerId = ownerId,
    logDate = logDate.toString(),
    logDateZoneId = logDateZoneId,
    dayBoundaryMinutes = dayBoundaryMinutes,
    createdAtEpochMillis = createdAt.toEpochMilli(),
    updatedAtEpochMillis = updatedAt.toEpochMilli(),
    deletedAtEpochMillis = deletedAt?.toEpochMilli(),
    syncStatus = syncStatus
)

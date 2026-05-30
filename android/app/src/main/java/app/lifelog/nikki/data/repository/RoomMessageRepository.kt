package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.local.dao.DailyThreadDao
import app.lifelog.nikki.data.local.dao.MessageDao
import app.lifelog.nikki.data.mapper.toDomain
import app.lifelog.nikki.data.mapper.toEntity
import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.SyncStatus
import app.lifelog.nikki.domain.repository.MessageRepository
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMessageRepository(
    private val dailyThreadDao: DailyThreadDao,
    private val messageDao: MessageDao
) : MessageRepository {
    override suspend fun saveMessage(message: Message): Message {
        val dailyThread = getOrCreateDailyThread(
            logDate = message.logDate,
            logDateZoneId = message.logDateZoneId,
            dayBoundaryMinutes = message.dayBoundaryMinutes,
            ownerId = message.ownerId
        )
        val savedMessage = message.copy(dailyThreadId = dailyThread.id)

        messageDao.insert(savedMessage.toEntity(dailyThread.id))

        return savedMessage
    }

    override suspend fun getOrCreateDailyThread(
        logDate: LocalDate,
        logDateZoneId: String,
        dayBoundaryMinutes: Int,
        ownerId: String
    ): DailyThread {
        val existing = dailyThreadDao.findByLogDate(
            ownerId = ownerId,
            logDate = logDate.toString(),
            logDateZoneId = logDateZoneId,
            dayBoundaryMinutes = dayBoundaryMinutes
        )

        if (existing != null) {
            return existing.toDomain()
        }

        val now = Instant.now()
        val dailyThread = DailyThread(
            id = UUID.randomUUID().toString(),
            ownerId = ownerId,
            logDate = logDate,
            logDateZoneId = logDateZoneId,
            dayBoundaryMinutes = dayBoundaryMinutes,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            syncStatus = SyncStatus.LOCAL_ONLY
        )

        dailyThreadDao.insert(dailyThread.toEntity())

        return dailyThread
    }

    override suspend fun getMessagesByDailyThreadId(dailyThreadId: String): List<Message> =
        messageDao.findByDailyThreadId(dailyThreadId).map { it.toDomain() }

    override suspend fun getMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<Message> = messageDao.findByLogDate(
        ownerId = ownerId,
        logDate = logDate.toString()
    ).map { it.toDomain() }

    override fun observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>> =
        messageDao.observeByDailyThreadId(dailyThreadId).map { messages ->
            messages.map { it.toDomain() }
        }

    override fun observeMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): Flow<List<Message>> = messageDao.observeByLogDate(
        ownerId = ownerId,
        logDate = logDate.toString()
    ).map { messages ->
        messages.map { it.toDomain() }
    }

    override fun observeMessagesForHistory(ownerId: String): Flow<List<Message>> =
        messageDao.observeByOwnerForHistory(ownerId).map { messages ->
            messages.map { it.toDomain() }
        }

    override suspend fun getMessagesByLogDateRange(
        start: LocalDate,
        endInclusive: LocalDate,
        ownerId: String
    ): List<Message> = messageDao.findByLogDateRange(
        ownerId = ownerId,
        startLogDate = start.toString(),
        endLogDate = endInclusive.toString()
    ).map { it.toDomain() }
}

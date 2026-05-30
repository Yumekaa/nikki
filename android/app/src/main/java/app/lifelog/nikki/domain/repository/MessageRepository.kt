package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.OwnerDefaults
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    suspend fun saveMessage(message: Message): Message

    suspend fun getOrCreateDailyThread(
        logDate: LocalDate,
        logDateZoneId: String = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
        dayBoundaryMinutes: Int = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): DailyThread

    suspend fun getMessagesByDailyThreadId(dailyThreadId: String): List<Message>

    suspend fun getMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): List<Message>

    fun observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>>

    fun observeMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): Flow<List<Message>>

    fun observeMessagesForHistory(
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): Flow<List<Message>>

    suspend fun getMessagesByLogDateRange(
        start: LocalDate,
        endInclusive: LocalDate,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): List<Message>
}

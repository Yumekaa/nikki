package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(message: MessageEntity): Long

    @Query(
        """
        SELECT * FROM messages
        WHERE dailyThreadId = :dailyThreadId
            AND deletedAtEpochMillis IS NULL
        ORDER BY createdAtEpochMillis ASC
        """
    )
    suspend fun findByDailyThreadId(dailyThreadId: String): List<MessageEntity>

    @Query(
        """
        SELECT * FROM messages
        WHERE dailyThreadId = :dailyThreadId
            AND deletedAtEpochMillis IS NULL
        ORDER BY createdAtEpochMillis ASC
        """
    )
    fun observeByDailyThreadId(dailyThreadId: String): Flow<List<MessageEntity>>

    @Query(
        """
        SELECT * FROM messages
        WHERE ownerId = :ownerId
            AND logDate = :logDate
            AND deletedAtEpochMillis IS NULL
        ORDER BY createdAtEpochMillis ASC
        """
    )
    suspend fun findByLogDate(ownerId: String, logDate: String): List<MessageEntity>

    @Query(
        """
        SELECT * FROM messages
        WHERE ownerId = :ownerId
            AND logDate = :logDate
            AND deletedAtEpochMillis IS NULL
        ORDER BY createdAtEpochMillis ASC
        """
    )
    fun observeByLogDate(ownerId: String, logDate: String): Flow<List<MessageEntity>>

    @Query(
        """
        SELECT * FROM messages
        WHERE ownerId = :ownerId
            AND deletedAtEpochMillis IS NULL
        ORDER BY logDate DESC, createdAtEpochMillis ASC
        """
    )
    fun observeByOwnerForHistory(ownerId: String): Flow<List<MessageEntity>>

    @Query(
        """
        SELECT * FROM messages
        WHERE ownerId = :ownerId
            AND logDate BETWEEN :startLogDate AND :endLogDate
            AND deletedAtEpochMillis IS NULL
        ORDER BY logDate ASC, createdAtEpochMillis ASC
        """
    )
    suspend fun findByLogDateRange(
        ownerId: String,
        startLogDate: String,
        endLogDate: String
    ): List<MessageEntity>
}

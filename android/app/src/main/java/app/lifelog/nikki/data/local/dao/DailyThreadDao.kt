package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.DailyThreadEntity

@Dao
interface DailyThreadDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(dailyThread: DailyThreadEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(dailyThread: DailyThreadEntity): Long

    @Query(
        """
        SELECT * FROM daily_threads
        WHERE ownerId = :ownerId
            AND logDate = :logDate
            AND logDateZoneId = :logDateZoneId
            AND dayBoundaryMinutes = :dayBoundaryMinutes
            AND deletedAtEpochMillis IS NULL
        LIMIT 1
        """
    )
    suspend fun findByLogDate(
        ownerId: String,
        logDate: String,
        logDateZoneId: String,
        dayBoundaryMinutes: Int
    ): DailyThreadEntity?

    @Query(
        """
        SELECT * FROM daily_threads
        WHERE id = :id
            AND deletedAtEpochMillis IS NULL
        LIMIT 1
        """
    )
    suspend fun findById(id: String): DailyThreadEntity?
}

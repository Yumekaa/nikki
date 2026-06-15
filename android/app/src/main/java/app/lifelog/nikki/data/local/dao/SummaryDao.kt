package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.SummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SummaryDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(summary: SummaryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(summary: SummaryEntity): Long

    @Query(
        """
        SELECT * FROM summaries
        WHERE ownerId = :ownerId
            AND summaryType = :summaryType
            AND periodStartLogDate = :periodStartLogDate
            AND periodEndLogDate = :periodEndLogDate
            AND deletedAtEpochMillis IS NULL
        ORDER BY generatedAtEpochMillis DESC
        """
    )
    suspend fun findByPeriod(
        ownerId: String,
        summaryType: String,
        periodStartLogDate: String,
        periodEndLogDate: String
    ): List<SummaryEntity>

    @Query(
        """
        SELECT * FROM summaries
        WHERE ownerId = :ownerId
            AND summaryType = :summaryType
            AND periodEndLogDate < :beforeLogDate
            AND deletedAtEpochMillis IS NULL
        ORDER BY periodEndLogDate DESC, generatedAtEpochMillis DESC
        LIMIT :limit
        """
    )
    suspend fun findRecentBySummaryType(
        ownerId: String,
        summaryType: String,
        beforeLogDate: String,
        limit: Int
    ): List<SummaryEntity>

    @Query(
        """
        SELECT * FROM summaries
        WHERE ownerId = :ownerId
            AND summaryType = :summaryType
            AND deletedAtEpochMillis IS NULL
        ORDER BY periodStartLogDate DESC, generatedAtEpochMillis DESC
        """
    )
    fun observeBySummaryType(ownerId: String, summaryType: String): Flow<List<SummaryEntity>>
}

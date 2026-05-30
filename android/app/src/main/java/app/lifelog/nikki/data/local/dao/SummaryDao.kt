package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.SummaryEntity

@Dao
interface SummaryDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(summary: SummaryEntity)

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
}

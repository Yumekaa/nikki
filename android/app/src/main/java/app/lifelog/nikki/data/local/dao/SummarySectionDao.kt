package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.SummarySectionEntity

@Dao
interface SummarySectionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(summarySection: SummarySectionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(summarySection: SummarySectionEntity): Long

    @Query(
        """
        SELECT * FROM summary_sections
        WHERE summaryId = :summaryId
            AND deletedAtEpochMillis IS NULL
        ORDER BY rank ASC, title ASC
        """
    )
    suspend fun findBySummaryId(summaryId: String): List<SummarySectionEntity>
}

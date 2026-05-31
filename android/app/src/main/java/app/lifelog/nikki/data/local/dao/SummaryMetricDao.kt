package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.SummaryMetricEntity

@Dao
interface SummaryMetricDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(summaryMetric: SummaryMetricEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(summaryMetric: SummaryMetricEntity): Long

    @Query(
        """
        SELECT * FROM summary_metrics
        WHERE summaryId = :summaryId
            AND deletedAtEpochMillis IS NULL
        ORDER BY metricType ASC, value DESC
        """
    )
    suspend fun findBySummaryId(summaryId: String): List<SummaryMetricEntity>
}

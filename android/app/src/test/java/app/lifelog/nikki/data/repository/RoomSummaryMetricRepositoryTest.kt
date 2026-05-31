package app.lifelog.nikki.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.local.entity.SummaryEntity
import app.lifelog.nikki.data.local.entity.SummaryMetricEntity
import app.lifelog.nikki.domain.model.MetricType
import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.SummaryMetric
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.model.SyncStatus
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomSummaryMetricRepositoryTest {
    private lateinit var database: NikkiDatabase
    private lateinit var repository: RoomSummaryMetricRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NikkiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomSummaryMetricRepository(database.summaryMetricDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun metrics_canBeReadBySummaryId() = runBlocking {
        database.summaryDao().insert(createSummary())
        database.summaryMetricDao().insert(createMetric())

        assertEquals(
            listOf(
                SummaryMetric(
                    id = "summary-metric-1",
                    ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                    summaryId = "summary-1",
                    metricType = MetricType.TAG_COUNT,
                    label = "#休息",
                    value = 2.0,
                    createdAt = Instant.parse("2026-04-26T19:00:00Z")
                )
            ),
            repository.getMetricsBySummaryId("summary-1")
        )
    }

    private fun createSummary(): SummaryEntity = SummaryEntity(
        id = "summary-1",
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        summaryType = SummaryType.DAILY,
        periodStartLogDate = "2026-04-26",
        periodEndLogDate = "2026-04-26",
        body = "A day with a good cafe drink.",
        aiComment = "Sounds like a good day.",
        promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
        generatedAtEpochMillis = Instant.parse("2026-04-26T19:00:00Z").toEpochMilli(),
        createdAtEpochMillis = Instant.parse("2026-04-26T19:00:00Z").toEpochMilli(),
        updatedAtEpochMillis = Instant.parse("2026-04-26T19:00:00Z").toEpochMilli(),
        deletedAtEpochMillis = null,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createMetric(): SummaryMetricEntity = SummaryMetricEntity(
        id = "summary-metric-1",
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        summaryId = "summary-1",
        metricType = MetricType.TAG_COUNT,
        label = "#休息",
        value = 2.0,
        createdAtEpochMillis = Instant.parse("2026-04-26T19:00:00Z").toEpochMilli(),
        deletedAtEpochMillis = null
    )
}

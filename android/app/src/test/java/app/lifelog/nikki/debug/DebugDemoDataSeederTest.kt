package app.lifelog.nikki.debug

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.local.entity.DailyThreadEntity
import app.lifelog.nikki.data.local.entity.TagEntity
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.SyncStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DebugDemoDataSeederTest {
    private lateinit var database: NikkiDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NikkiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun seed_canRunWhenDailyThreadAndTagAlreadyExist() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread(id = "existing-day", logDate = "2026-05-31"))
        database.tagDao().insert(createTag(id = "existing-tag-cleanup", name = "#片付け"))

        DebugDemoDataSeeder.seed(database)
        DebugDemoDataSeeder.seed(database)

        val todayMessages = database.messageDao().findByLogDate(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            logDate = "2026-05-31"
        )
        val todayTags = database.tagDao().findByLogDate(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            logDate = "2026-05-31"
        )

        assertEquals(2, todayMessages.size)
        assertTrue(todayMessages.all { it.dailyThreadId == "existing-day" })
        assertEquals(listOf("#片付け"), todayTags.map { it.name })
        assertEquals("existing-tag-cleanup", todayTags.single().id)
    }

    private fun createDailyThread(id: String, logDate: String): DailyThreadEntity =
        DailyThreadEntity(
            id = id,
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            logDate = logDate,
            logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
            createdAtEpochMillis = 1_780_208_400_000L,
            updatedAtEpochMillis = 1_780_208_400_000L,
            deletedAtEpochMillis = null,
            syncStatus = SyncStatus.LOCAL_ONLY
        )

    private fun createTag(id: String, name: String): TagEntity =
        TagEntity(
            id = id,
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            name = name,
            createdAtEpochMillis = 1_780_208_400_000L,
            updatedAtEpochMillis = 1_780_208_400_000L,
            deletedAtEpochMillis = null,
            syncStatus = SyncStatus.LOCAL_ONLY
        )
}

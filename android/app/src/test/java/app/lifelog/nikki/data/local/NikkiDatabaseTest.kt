package app.lifelog.nikki.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.data.local.entity.DailyThreadEntity
import app.lifelog.nikki.data.local.entity.MessageEntity
import app.lifelog.nikki.data.local.entity.MessageTagEntity
import app.lifelog.nikki.data.local.entity.SummaryEntity
import app.lifelog.nikki.data.local.entity.SummaryMetricEntity
import app.lifelog.nikki.data.local.entity.TagEntity
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.MetricType
import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.model.SyncStatus
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NikkiDatabaseTest {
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
    fun dailyThread_canBeInsertedAndFoundByLogDate() = runBlocking {
        val dailyThread = createDailyThread()

        database.dailyThreadDao().insert(dailyThread)

        val actual = database.dailyThreadDao().findByLogDate(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            logDate = "2026-04-27",
            logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
        )

        assertEquals(dailyThread, actual)
    }

    @Test
    fun message_canBeInsertedAndFoundByDailyThreadIdAndLogDateRange() = runBlocking {
        val dailyThread = createDailyThread()
        val message = createMessage()

        database.dailyThreadDao().insert(dailyThread)
        database.messageDao().insert(message)

        assertEquals(
            listOf(message),
            database.messageDao().findByDailyThreadId("daily-thread-1")
        )
        assertEquals(
            listOf(message),
            database.messageDao().findByLogDate(OwnerDefaults.LOCAL_OWNER_ID, "2026-04-27")
        )
        assertEquals(
            listOf(message),
            database.messageDao().findByLogDateRange(
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                startLogDate = "2026-04-26",
                endLogDate = "2026-04-28"
            )
        )
    }

    @Test
    fun messageQuery_excludesLogicallyDeletedMessages() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(
            createMessage(
                id = "message-deleted",
                deletedAtEpochMillis = 1_775_000_000_000
            )
        )

        val actual = database.messageDao().findByLogDate(OwnerDefaults.LOCAL_OWNER_ID, "2026-04-27")

        assertEquals(emptyList<MessageEntity>(), actual)
    }

    @Test
    fun tag_canBeLinkedToMessage() = runBlocking {
        val tag = createTag()

        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(createMessage())
        database.tagDao().insert(tag)
        database.messageTagDao().insert(
            MessageTagEntity(
                messageId = "message-1",
                tagId = "tag-1",
                createdAtEpochMillis = 1_775_000_000_000,
                deletedAtEpochMillis = null
            )
        )

        val actual = database.tagDao().findByMessageId("message-1")

        assertEquals(listOf(tag), actual)
    }

    @Test
    fun summaryMetric_canBeLinkedToSummary() = runBlocking {
        val summary = createSummary()
        val summaryMetric = createSummaryMetric()

        database.summaryDao().insert(summary)
        database.summaryMetricDao().insert(summaryMetric)

        val actual = database.summaryMetricDao().findBySummaryId("summary-1")

        assertEquals(listOf(summaryMetric), actual)
    }

    @Test
    fun messageInsert_failsWhenDailyThreadDoesNotExist() {
        assertThrows(Exception::class.java) {
            runBlocking {
                database.messageDao().insert(createMessage())
            }
        }
    }

    @Test
    fun typeConverters_convertInstantAndLocalDateValues() {
        val converters = app.lifelog.nikki.data.local.converter.RoomTypeConverters()
        val instant = Instant.parse("2026-04-26T19:00:00Z")
        val localDate = LocalDate.parse("2026-04-27")

        assertEquals(
            instant,
            converters.epochMillisToInstant(converters.instantToEpochMillis(instant))
        )
        assertEquals(
            localDate,
            converters.isoStringToLocalDate(converters.localDateToIsoString(localDate))
        )
    }

    private fun createDailyThread(): DailyThreadEntity = DailyThreadEntity(
        id = "daily-thread-1",
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        logDate = "2026-04-27",
        logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
        dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
        createdAtEpochMillis = 1_775_000_000_000,
        updatedAtEpochMillis = 1_775_000_000_000,
        deletedAtEpochMillis = null,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createMessage(
        id: String = "message-1",
        deletedAtEpochMillis: Long? = null
    ): MessageEntity = MessageEntity(
        id = id,
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        dailyThreadId = "daily-thread-1",
        logDate = "2026-04-27",
        logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
        dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
        role = MessageRole.USER,
        text = "Frappuccino was good",
        replyRequested = true,
        source = Source.ANDROID,
        occurredAtEpochMillis = null,
        createdAtEpochMillis = 1_775_000_000_001,
        updatedAtEpochMillis = 1_775_000_000_001,
        deletedAtEpochMillis = deletedAtEpochMillis,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createTag(): TagEntity = TagEntity(
        id = "tag-1",
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        name = "good food",
        createdAtEpochMillis = 1_775_000_000_000,
        updatedAtEpochMillis = 1_775_000_000_000,
        deletedAtEpochMillis = null,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createSummary(): SummaryEntity = SummaryEntity(
        id = "summary-1",
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        summaryType = SummaryType.DAILY,
        periodStartLogDate = "2026-04-27",
        periodEndLogDate = "2026-04-27",
        body = "A day with a good cafe drink.",
        aiComment = "Sounds like a good day.",
        promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
        generatedAtEpochMillis = 1_775_000_000_100,
        createdAtEpochMillis = 1_775_000_000_100,
        updatedAtEpochMillis = 1_775_000_000_100,
        deletedAtEpochMillis = null,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createSummaryMetric(): SummaryMetricEntity = SummaryMetricEntity(
        id = "summary-metric-1",
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        summaryId = "summary-1",
        metricType = MetricType.TAG_COUNT,
        label = "good food",
        value = 1.0,
        createdAtEpochMillis = 1_775_000_000_100,
        deletedAtEpochMillis = null
    )
}

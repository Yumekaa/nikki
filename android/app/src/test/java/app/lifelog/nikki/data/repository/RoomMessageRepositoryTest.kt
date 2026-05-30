package app.lifelog.nikki.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.local.entity.MessageEntity
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.model.SyncStatus
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomMessageRepositoryTest {
    private lateinit var database: NikkiDatabase
    private lateinit var repository: RoomMessageRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NikkiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomMessageRepository(
            dailyThreadDao = database.dailyThreadDao(),
            messageDao = database.messageDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveMessage_createsDailyThreadWhenMissing() = runBlocking {
        val message = createMessage(id = "message-1")

        val savedMessage = repository.saveMessage(message)

        assertNotNull(savedMessage.dailyThreadId)
        assertEquals(
            savedMessage.dailyThreadId,
            database.dailyThreadDao().findByLogDate(
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                logDate = "2026-04-27",
                logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
                dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
            )?.id
        )
    }

    @Test
    fun saveMessage_reusesDailyThreadForSameLogDate() = runBlocking {
        val first = repository.saveMessage(createMessage(id = "message-1"))
        val second = repository.saveMessage(createMessage(id = "message-2"))

        assertEquals(first.dailyThreadId, second.dailyThreadId)
    }

    @Test
    fun saveMessage_createsDifferentDailyThreadForDifferentLogDate() = runBlocking {
        val first = repository.saveMessage(createMessage(id = "message-1"))
        val second = repository.saveMessage(
            createMessage(
                id = "message-2",
                logDate = LocalDate.parse("2026-04-28")
            )
        )

        assertNotEquals(first.dailyThreadId, second.dailyThreadId)
    }

    @Test
    fun messages_canBeReadByDailyThreadAndLogDateAndRange() = runBlocking {
        val first = repository.saveMessage(
            createMessage(
                id = "message-1",
                logDate = LocalDate.parse("2026-04-27"),
                createdAt = Instant.parse("2026-04-27T01:00:00Z")
            )
        )
        val second = repository.saveMessage(
            createMessage(
                id = "message-2",
                logDate = LocalDate.parse("2026-04-28"),
                createdAt = Instant.parse("2026-04-28T01:00:00Z")
            )
        )

        assertEquals(
            listOf(first),
            repository.getMessagesByDailyThreadId(first.dailyThreadId!!)
        )
        assertEquals(
            listOf(first),
            repository.getMessagesByLogDate(LocalDate.parse("2026-04-27"))
        )
        assertEquals(
            listOf(first, second),
            repository.getMessagesByLogDateRange(
                start = LocalDate.parse("2026-04-27"),
                endInclusive = LocalDate.parse("2026-04-28")
            )
        )
    }

    @Test
    fun messageFlows_emitSavedMessages() = runBlocking {
        val savedMessage = repository.saveMessage(createMessage(id = "message-1"))

        assertEquals(
            listOf(savedMessage),
            repository.observeMessagesByDailyThreadId(savedMessage.dailyThreadId!!).first()
        )
        assertEquals(
            listOf(savedMessage),
            repository.observeMessagesByLogDate(LocalDate.parse("2026-04-27")).first()
        )
    }

    @Test
    fun observeMessagesForHistory_emitsMessagesByLogDateDescending() = runBlocking {
        val older = repository.saveMessage(
            createMessage(
                id = "message-older",
                logDate = LocalDate.parse("2026-04-27"),
                createdAt = Instant.parse("2026-04-27T02:00:00Z")
            )
        )
        val newerFirst = repository.saveMessage(
            createMessage(
                id = "message-newer-first",
                logDate = LocalDate.parse("2026-04-28"),
                createdAt = Instant.parse("2026-04-28T01:00:00Z")
            )
        )
        val newerSecond = repository.saveMessage(
            createMessage(
                id = "message-newer-second",
                logDate = LocalDate.parse("2026-04-28"),
                createdAt = Instant.parse("2026-04-28T02:00:00Z")
            )
        )

        assertEquals(
            listOf(newerFirst, newerSecond, older),
            repository.observeMessagesForHistory().first()
        )
    }

    @Test
    fun messageQueries_excludeLogicallyDeletedMessages() = runBlocking {
        val visible = repository.saveMessage(createMessage(id = "message-visible"))
        database.messageDao().insert(
            createMessageEntity(
                id = "message-deleted",
                dailyThreadId = visible.dailyThreadId!!,
                deletedAtEpochMillis = Instant.parse("2026-04-27T02:00:00Z").toEpochMilli()
            )
        )

        assertEquals(
            listOf(visible),
            repository.getMessagesByLogDate(LocalDate.parse("2026-04-27"))
        )
    }

    private fun createMessage(
        id: String,
        logDate: LocalDate = LocalDate.parse("2026-04-27"),
        createdAt: Instant = Instant.parse("2026-04-27T01:00:00Z")
    ): Message = Message(
        id = id,
        logDate = logDate,
        role = MessageRole.USER,
        text = "Frappuccino was good",
        replyRequested = true,
        createdAt = createdAt,
        updatedAt = createdAt
    )

    private fun createMessageEntity(
        id: String,
        dailyThreadId: String,
        deletedAtEpochMillis: Long?
    ): MessageEntity = MessageEntity(
        id = id,
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        dailyThreadId = dailyThreadId,
        logDate = "2026-04-27",
        logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
        dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
        role = MessageRole.USER,
        text = "Deleted message",
        replyRequested = true,
        source = Source.ANDROID,
        occurredAtEpochMillis = null,
        createdAtEpochMillis = Instant.parse("2026-04-27T02:00:00Z").toEpochMilli(),
        updatedAtEpochMillis = Instant.parse("2026-04-27T02:00:00Z").toEpochMilli(),
        deletedAtEpochMillis = deletedAtEpochMillis,
        syncStatus = SyncStatus.LOCAL_ONLY
    )
}

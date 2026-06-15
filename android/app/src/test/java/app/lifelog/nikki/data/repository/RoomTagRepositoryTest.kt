package app.lifelog.nikki.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.local.entity.DailyThreadEntity
import app.lifelog.nikki.data.local.entity.MessageEntity
import app.lifelog.nikki.data.local.entity.MessageTagEntity
import app.lifelog.nikki.data.local.entity.TagEntity
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.model.SyncStatus
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomTagRepositoryTest {
    private lateinit var database: NikkiDatabase
    private lateinit var repository: RoomTagRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NikkiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomTagRepository(
            tagDao = database.tagDao(),
            messageTagDao = database.messageTagDao(),
            idProvider = { "tag-generated" },
            nowProvider = { Instant.parse("2026-04-27T00:00:00Z") }
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveGeneratedTags_createsTagAndMessageTagLinks() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(createMessage(id = "message-1"))
        database.messageDao().insert(createMessage(id = "message-2"))

        repository.saveGeneratedTags(
            listOf(
                GeneratedTag(
                    name = "#おいしい発見",
                    normalizedName = "おいしい発見",
                    messageIds = listOf("message-1", "message-2"),
                    confidence = 0.86
                )
            )
        )

        val firstMessageTags = database.tagDao().findByMessageId("message-1")
        val secondMessageTags = database.tagDao().findByMessageId("message-2")

        assertEquals(listOf("#おいしい発見"), firstMessageTags.map { it.name })
        assertEquals(listOf("#おいしい発見"), secondMessageTags.map { it.name })
    }

    @Test
    fun saveGeneratedTags_reusesExistingTagAndDoesNotDuplicateLinks() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(createMessage(id = "message-1"))
        database.tagDao().insert(createTag(id = "tag-existing", name = "#おいしい発見"))

        val generatedTag = GeneratedTag(
            name = "#おいしい発見",
            normalizedName = "おいしい発見",
            messageIds = listOf("message-1", "message-1"),
            confidence = 0.86
        )

        repository.saveGeneratedTags(listOf(generatedTag))
        repository.saveGeneratedTags(listOf(generatedTag))

        val tags = database.tagDao().findByMessageId("message-1")

        assertEquals(listOf("#おいしい発見"), tags.map { it.name })
        assertEquals("tag-existing", tags.single().id)
    }

    @Test
    fun saveGeneratedTags_doesNotChangeMessageText() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(createMessage(id = "message-1"))

        repository.saveGeneratedTags(
            listOf(
                GeneratedTag(
                    name = "#おいしい発見",
                    normalizedName = "おいしい発見",
                    messageIds = listOf("message-1"),
                    confidence = 0.86
                )
            )
        )

        val messages = database.messageDao().findByDailyThreadId("daily-thread-1")

        assertEquals("Frappuccino was good", messages.single().text)
    }

    @Test
    fun getTagNamesByLogDate_returnsDistinctTagsForDay() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(createMessage(id = "message-1"))
        database.messageDao().insert(createMessage(id = "message-2"))
        database.tagDao().insert(createTag(id = "tag-cafe", name = "#カフェ"))
        database.tagDao().insert(createTag(id = "tag-walk", name = "#散歩"))
        database.messageTagDao().insert(createMessageTag(messageId = "message-1", tagId = "tag-cafe"))
        database.messageTagDao().insert(createMessageTag(messageId = "message-1", tagId = "tag-walk"))
        database.messageTagDao().insert(createMessageTag(messageId = "message-2", tagId = "tag-cafe"))

        val actual = repository.getTagNamesByLogDate(LocalDate.parse("2026-04-27"))

        assertEquals(listOf("#カフェ", "#散歩"), actual)
    }

    @Test
    fun getExistingTagCandidates_returnsFrequentRecentTags() = runBlocking {
        database.dailyThreadDao().insert(createDailyThread())
        database.messageDao().insert(createMessage(id = "message-1"))
        database.messageDao().insert(createMessage(id = "message-2"))
        database.tagDao().insert(createTag(id = "tag-cafe", name = "#カフェ"))
        database.tagDao().insert(createTag(id = "tag-walk", name = "#散歩"))
        database.messageTagDao().insert(createMessageTag(messageId = "message-1", tagId = "tag-cafe"))
        database.messageTagDao().insert(createMessageTag(messageId = "message-2", tagId = "tag-cafe"))
        database.messageTagDao().insert(createMessageTag(messageId = "message-2", tagId = "tag-walk"))

        val actual = repository.getExistingTagCandidates(
            startLogDate = LocalDate.parse("2026-04-20"),
            endLogDate = LocalDate.parse("2026-04-27"),
            limit = 10
        )

        assertEquals(listOf("#カフェ", "#散歩"), actual.map { it.name })
        assertEquals(listOf(2, 1), actual.map { it.usageCount })
        assertEquals("カフェ", actual.first().normalizedName)
        assertEquals(LocalDate.parse("2026-04-27"), actual.first().lastUsedLogDate)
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

    private fun createMessage(id: String): MessageEntity = MessageEntity(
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
        deletedAtEpochMillis = null,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createTag(id: String, name: String): TagEntity = TagEntity(
        id = id,
        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
        name = name,
        createdAtEpochMillis = 1_775_000_000_000,
        updatedAtEpochMillis = 1_775_000_000_000,
        deletedAtEpochMillis = null,
        syncStatus = SyncStatus.LOCAL_ONLY
    )

    private fun createMessageTag(messageId: String, tagId: String): MessageTagEntity =
        MessageTagEntity(
            messageId = messageId,
            tagId = tagId,
            createdAtEpochMillis = 1_775_000_000_000,
            deletedAtEpochMillis = null
        )
}

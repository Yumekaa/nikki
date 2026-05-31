package app.lifelog.nikki.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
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
class RoomSummaryRepositoryTest {
    private lateinit var database: NikkiDatabase
    private lateinit var repository: RoomSummaryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NikkiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomSummaryRepository(database.summaryDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun summary_canBeSavedAndReadByPeriod() = runBlocking {
        val summary = createSummary()

        repository.saveSummary(summary)

        assertEquals(
            listOf(summary),
            repository.getSummariesByPeriod(
                summaryType = SummaryType.DAILY,
                periodStartLogDate = LocalDate.parse("2026-04-26"),
                periodEndLogDate = LocalDate.parse("2026-04-26")
            )
        )
    }

    private fun createSummary(): Summary = Summary(
        id = "summary-1",
        summaryType = SummaryType.DAILY,
        periodStartLogDate = LocalDate.parse("2026-04-26"),
        periodEndLogDate = LocalDate.parse("2026-04-26"),
        body = "A day with a good cafe drink.",
        aiComment = "Sounds like a good day.",
        promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
        generatedAt = Instant.parse("2026-04-26T19:00:00Z"),
        createdAt = Instant.parse("2026-04-26T19:00:00Z"),
        updatedAt = Instant.parse("2026-04-26T19:00:00Z")
    )
}

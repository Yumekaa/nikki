package app.lifelog.nikki.data.local

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NikkiDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        context.deleteDatabase(TEST_DB)
    }

    @Test
    fun migration2To3_removesSummaryBodyWithoutDroppingExistingData() {
        val helper = openVersion2Database()
        val db = helper.writableDatabase
        try {
            db.insertVersion2Data()

            MIGRATION_2_3.migrate(db)

            assertEquals("今日のログ", db.querySingleString("SELECT text FROM messages WHERE id = 'message-1'"))
            assertEquals("個人開発", db.querySingleString("SELECT name FROM tags WHERE id = 'tag-1'"))
            assertEquals(
                "よく進んだ日でした。",
                db.querySingleString("SELECT aiComment FROM summaries WHERE id = 'summary-1'")
            )
            assertEquals(
                "個人開発",
                db.querySingleString("SELECT label FROM summary_metrics WHERE id = 'summary-metric-1'")
            )
            assertEquals(
                "今日の発見",
                db.querySingleString("SELECT title FROM summary_sections WHERE id = 'summary-section-1'")
            )
            assertFalse(db.tableHasColumn("summaries", "body"))
        } finally {
            helper.close()
        }
    }

    private fun openVersion2Database(): SupportSQLiteOpenHelper {
        context.deleteDatabase(TEST_DB)
        return FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(TEST_DB)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(2) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.createVersion2Schema()
                        }

                        override fun onUpgrade(
                            db: SupportSQLiteDatabase,
                            oldVersion: Int,
                            newVersion: Int
                        ) = Unit
                    }
                )
                .build()
        )
    }

    private fun SupportSQLiteDatabase.createVersion2Schema() {
        execSQL(
            """
            CREATE TABLE daily_threads (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                logDate TEXT NOT NULL,
                logDateZoneId TEXT NOT NULL,
                dayBoundaryMinutes INTEGER NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                updatedAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                syncStatus TEXT NOT NULL
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE TABLE messages (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                dailyThreadId TEXT NOT NULL,
                logDate TEXT NOT NULL,
                logDateZoneId TEXT NOT NULL,
                dayBoundaryMinutes INTEGER NOT NULL,
                role TEXT NOT NULL,
                text TEXT NOT NULL,
                replyRequested INTEGER NOT NULL,
                source TEXT NOT NULL,
                occurredAtEpochMillis INTEGER,
                createdAtEpochMillis INTEGER NOT NULL,
                updatedAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                syncStatus TEXT NOT NULL,
                FOREIGN KEY(dailyThreadId) REFERENCES daily_threads(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE TABLE tags (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                name TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                updatedAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                syncStatus TEXT NOT NULL
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE TABLE message_tags (
                messageId TEXT NOT NULL,
                tagId TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                PRIMARY KEY(messageId, tagId),
                FOREIGN KEY(messageId) REFERENCES messages(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(tagId) REFERENCES tags(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE TABLE summaries (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                summaryType TEXT NOT NULL,
                periodStartLogDate TEXT NOT NULL,
                periodEndLogDate TEXT NOT NULL,
                body TEXT NOT NULL,
                aiComment TEXT,
                promptProfileId TEXT NOT NULL,
                generatedAtEpochMillis INTEGER NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                updatedAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                syncStatus TEXT NOT NULL
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE TABLE summary_metrics (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                summaryId TEXT NOT NULL,
                metricType TEXT NOT NULL,
                label TEXT NOT NULL,
                value REAL NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                FOREIGN KEY(summaryId) REFERENCES summaries(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE TABLE summary_sections (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                summaryId TEXT NOT NULL,
                sectionType TEXT NOT NULL,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                sourceMessageIds TEXT NOT NULL,
                rank INTEGER NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL,
                deletedAtEpochMillis INTEGER,
                FOREIGN KEY(summaryId) REFERENCES summaries(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        execSQL(
            """
            CREATE INDEX index_summaries_ownerId_summaryType_periodStartLogDate_periodEndLogDate
            ON summaries(ownerId, summaryType, periodStartLogDate, periodEndLogDate)
            """.trimIndent()
        )
    }

    private fun SupportSQLiteDatabase.insertVersion2Data() {
        execSQL(
            """
            INSERT INTO daily_threads (
                id,
                ownerId,
                logDate,
                logDateZoneId,
                dayBoundaryMinutes,
                createdAtEpochMillis,
                updatedAtEpochMillis,
                deletedAtEpochMillis,
                syncStatus
            ) VALUES (
                'daily-thread-1',
                'local',
                '2026-06-19',
                'Asia/Tokyo',
                240,
                1781794800000,
                1781794800000,
                NULL,
                'LOCAL_ONLY'
            )
            """.trimIndent()
        )
        execSQL(
            """
            INSERT INTO messages (
                id,
                ownerId,
                dailyThreadId,
                logDate,
                logDateZoneId,
                dayBoundaryMinutes,
                role,
                text,
                replyRequested,
                source,
                occurredAtEpochMillis,
                createdAtEpochMillis,
                updatedAtEpochMillis,
                deletedAtEpochMillis,
                syncStatus
            ) VALUES (
                'message-1',
                'local',
                'daily-thread-1',
                '2026-06-19',
                'Asia/Tokyo',
                240,
                'USER',
                '今日のログ',
                1,
                'ANDROID',
                NULL,
                1781794800001,
                1781794800001,
                NULL,
                'LOCAL_ONLY'
            )
            """.trimIndent()
        )
        execSQL(
            """
            INSERT INTO tags (
                id,
                ownerId,
                name,
                createdAtEpochMillis,
                updatedAtEpochMillis,
                deletedAtEpochMillis,
                syncStatus
            ) VALUES (
                'tag-1',
                'local',
                '個人開発',
                1781794800002,
                1781794800002,
                NULL,
                'LOCAL_ONLY'
            )
            """.trimIndent()
        )
        execSQL(
            """
            INSERT INTO message_tags (
                messageId,
                tagId,
                createdAtEpochMillis,
                deletedAtEpochMillis
            ) VALUES (
                'message-1',
                'tag-1',
                1781794800003,
                NULL
            )
            """.trimIndent()
        )
        execSQL(
            """
            INSERT INTO summaries (
                id,
                ownerId,
                summaryType,
                periodStartLogDate,
                periodEndLogDate,
                body,
                aiComment,
                promptProfileId,
                generatedAtEpochMillis,
                createdAtEpochMillis,
                updatedAtEpochMillis,
                deletedAtEpochMillis,
                syncStatus
            ) VALUES (
                'summary-1',
                'local',
                'daily',
                '2026-06-19',
                '2026-06-19',
                '旧本文',
                'よく進んだ日でした。',
                'summary-friendly-default',
                1781794800100,
                1781794800100,
                1781794800100,
                NULL,
                'LOCAL_ONLY'
            )
            """.trimIndent()
        )
        execSQL(
            """
            INSERT INTO summary_metrics (
                id,
                ownerId,
                summaryId,
                metricType,
                label,
                value,
                createdAtEpochMillis,
                deletedAtEpochMillis
            ) VALUES (
                'summary-metric-1',
                'local',
                'summary-1',
                'tag_count',
                '個人開発',
                1.0,
                1781794800101,
                NULL
            )
            """.trimIndent()
        )
        execSQL(
            """
            INSERT INTO summary_sections (
                id,
                ownerId,
                summaryId,
                sectionType,
                title,
                body,
                sourceMessageIds,
                rank,
                createdAtEpochMillis,
                deletedAtEpochMillis
            ) VALUES (
                'summary-section-1',
                'local',
                'summary-1',
                'daily_discovery',
                '今日の発見',
                '短い時間でも前に進みました。',
                '["message-1"]',
                1,
                1781794800102,
                NULL
            )
            """.trimIndent()
        )
    }

    private fun SupportSQLiteDatabase.querySingleString(sql: String): String {
        query(sql).use { cursor ->
            check(cursor.moveToFirst()) { "Expected one row for query: $sql" }
            return cursor.getString(0)
        }
    }

    private fun SupportSQLiteDatabase.tableHasColumn(tableName: String, columnName: String): Boolean {
        query("PRAGMA table_info($tableName)").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == columnName) {
                    return true
                }
            }
            return false
        }
    }

    private companion object {
        const val TEST_DB = "nikki-migration-test"
    }
}

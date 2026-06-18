package app.lifelog.nikki.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS summary_sections (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS index_summary_sections_summaryId ON summary_sections(summaryId)")
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_summary_sections_ownerId_summaryId_sectionType
            ON summary_sections(ownerId, summaryId, sectionType)
            """.trimIndent()
        )
    }
}

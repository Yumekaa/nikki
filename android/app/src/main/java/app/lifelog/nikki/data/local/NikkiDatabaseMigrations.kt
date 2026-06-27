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

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS __summary_metrics_backup")
        db.execSQL("DROP TABLE IF EXISTS __summary_sections_backup")
        db.execSQL("CREATE TEMP TABLE __summary_metrics_backup AS SELECT * FROM summary_metrics")
        db.execSQL("CREATE TEMP TABLE __summary_sections_backup AS SELECT * FROM summary_sections")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS summaries_new (
                id TEXT NOT NULL PRIMARY KEY,
                ownerId TEXT NOT NULL,
                summaryType TEXT NOT NULL,
                periodStartLogDate TEXT NOT NULL,
                periodEndLogDate TEXT NOT NULL,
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
        db.execSQL(
            """
            INSERT INTO summaries_new (
                id,
                ownerId,
                summaryType,
                periodStartLogDate,
                periodEndLogDate,
                aiComment,
                promptProfileId,
                generatedAtEpochMillis,
                createdAtEpochMillis,
                updatedAtEpochMillis,
                deletedAtEpochMillis,
                syncStatus
            )
            SELECT
                id,
                ownerId,
                summaryType,
                periodStartLogDate,
                periodEndLogDate,
                aiComment,
                promptProfileId,
                generatedAtEpochMillis,
                createdAtEpochMillis,
                updatedAtEpochMillis,
                deletedAtEpochMillis,
                syncStatus
            FROM summaries
            """.trimIndent()
        )
        db.execSQL("DROP INDEX IF EXISTS index_summaries_ownerId_summaryType_periodStartLogDate_periodEndLogDate")
        db.execSQL("DROP TABLE summaries")
        db.execSQL("ALTER TABLE summaries_new RENAME TO summaries")
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_summaries_ownerId_summaryType_periodStartLogDate_periodEndLogDate
            ON summaries(ownerId, summaryType, periodStartLogDate, periodEndLogDate)
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT OR IGNORE INTO summary_metrics (
                id,
                ownerId,
                summaryId,
                metricType,
                label,
                value,
                createdAtEpochMillis,
                deletedAtEpochMillis
            )
            SELECT
                id,
                ownerId,
                summaryId,
                metricType,
                label,
                value,
                createdAtEpochMillis,
                deletedAtEpochMillis
            FROM __summary_metrics_backup
            WHERE summaryId IN (SELECT id FROM summaries)
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT OR IGNORE INTO summary_sections (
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
            )
            SELECT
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
            FROM __summary_sections_backup
            WHERE summaryId IN (SELECT id FROM summaries)
            """.trimIndent()
        )
        db.execSQL("DROP TABLE __summary_metrics_backup")
        db.execSQL("DROP TABLE __summary_sections_backup")
    }
}

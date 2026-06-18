package app.lifelog.nikki.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import app.lifelog.nikki.data.local.converter.RoomTypeConverters
import app.lifelog.nikki.data.local.dao.DailyThreadDao
import app.lifelog.nikki.data.local.dao.MessageDao
import app.lifelog.nikki.data.local.dao.MessageTagDao
import app.lifelog.nikki.data.local.dao.SummaryDao
import app.lifelog.nikki.data.local.dao.SummaryMetricDao
import app.lifelog.nikki.data.local.dao.SummarySectionDao
import app.lifelog.nikki.data.local.dao.TagDao
import app.lifelog.nikki.data.local.entity.DailyThreadEntity
import app.lifelog.nikki.data.local.entity.MessageEntity
import app.lifelog.nikki.data.local.entity.MessageTagEntity
import app.lifelog.nikki.data.local.entity.SummaryEntity
import app.lifelog.nikki.data.local.entity.SummaryMetricEntity
import app.lifelog.nikki.data.local.entity.SummarySectionEntity
import app.lifelog.nikki.data.local.entity.TagEntity

@Database(
    entities = [
        DailyThreadEntity::class,
        MessageEntity::class,
        TagEntity::class,
        MessageTagEntity::class,
        SummaryEntity::class,
        SummaryMetricEntity::class,
        SummarySectionEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(RoomTypeConverters::class)
abstract class NikkiDatabase : RoomDatabase() {
    abstract fun dailyThreadDao(): DailyThreadDao

    abstract fun messageDao(): MessageDao

    abstract fun tagDao(): TagDao

    abstract fun messageTagDao(): MessageTagDao

    abstract fun summaryDao(): SummaryDao

    abstract fun summaryMetricDao(): SummaryMetricDao

    abstract fun summarySectionDao(): SummarySectionDao

    companion object {
        const val DATABASE_NAME = "nikki.db"
    }
}

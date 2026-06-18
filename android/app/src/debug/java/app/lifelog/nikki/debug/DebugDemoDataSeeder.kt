package app.lifelog.nikki.debug

import app.lifelog.nikki.data.local.NikkiDatabase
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DebugDemoDataSeeder {
    suspend fun seed(database: NikkiDatabase) = withContext(Dispatchers.IO) {
        val baseTime = 946_684_800_000L
        val days = listOf(
            DemoDay(
                id = "debug-day-2000-01-03",
                logDate = "2000-01-03",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2000-01-03-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】今日はサンプル用に部屋を片付けたことにする。実際のログではありません。",
                        replyRequested = true,
                        createdAtOffset = 500
                    ),
                    DemoMessage(
                        id = "debug-message-2000-01-03-2",
                        role = MessageRole.ASSISTANT,
                        text = "【デモ返信】これは表示確認用のAIメッセージです。",
                        replyRequested = true,
                        createdAtOffset = 800
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2000-01-02",
                logDate = "2000-01-02",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2000-01-02-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】朝の散歩ログのサンプル。タグ表示確認用。",
                        replyRequested = false,
                        createdAtOffset = 1_000
                    ),
                    DemoMessage(
                        id = "debug-message-2000-01-02-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】カフェで作業したというサンプル文。実際の行動ではありません。",
                        replyRequested = true,
                        createdAtOffset = 2_000
                    ),
                    DemoMessage(
                        id = "debug-message-2000-01-02-3",
                        role = MessageRole.ASSISTANT,
                        text = "【デモ返信】タグ付き履歴の見た目を確認するための返信です。",
                        replyRequested = true,
                        createdAtOffset = 3_000
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2000-01-01",
                logDate = "2000-01-01",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2000-01-01-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】日次サマリー表示確認用の古いサンプルログ。",
                        replyRequested = true,
                        createdAtOffset = 4_000
                    ),
                    DemoMessage(
                        id = "debug-message-2000-01-01-2",
                        role = MessageRole.ASSISTANT,
                        text = "【デモ返信】サマリー詳細の表示確認に使う返信です。",
                        replyRequested = true,
                        createdAtOffset = 5_000
                    )
                )
            )
        )

        days.forEach { day ->
            val dailyThreadId = getOrCreateDailyThreadId(
                database = database,
                day = day,
                baseTime = baseTime
            )
            day.messages.forEach { message ->
                database.messageDao().insertIgnore(
                    MessageEntity(
                        id = message.id,
                        ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                        dailyThreadId = dailyThreadId,
                        logDate = day.logDate,
                        logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
                        dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
                        role = message.role,
                        text = message.text,
                        replyRequested = message.replyRequested,
                        source = Source.ANDROID,
                        occurredAtEpochMillis = null,
                        createdAtEpochMillis = baseTime + message.createdAtOffset,
                        updatedAtEpochMillis = baseTime + message.createdAtOffset,
                        deletedAtEpochMillis = null,
                        syncStatus = SyncStatus.LOCAL_ONLY
                    )
                )
            }
        }

        val tags = listOf(
            DemoTag("debug-tag-demo", "#デモ", listOf("debug-message-2000-01-03-1")),
            DemoTag("debug-tag-walk", "#散歩サンプル", listOf("debug-message-2000-01-02-1")),
            DemoTag("debug-tag-cafe", "#カフェサンプル", listOf("debug-message-2000-01-02-2")),
            DemoTag("debug-tag-focus", "#集中サンプル", listOf("debug-message-2000-01-02-2")),
            DemoTag("debug-tag-summary", "#サマリーサンプル", listOf("debug-message-2000-01-01-1"))
        )
        tags.forEach { tag ->
            val tagId = getOrCreateTagId(
                database = database,
                tag = tag,
                baseTime = baseTime
            )
            tag.messageIds.forEach { messageId ->
                database.messageTagDao().insertIgnore(
                    MessageTagEntity(
                        messageId = messageId,
                        tagId = tagId,
                        createdAtEpochMillis = baseTime,
                        deletedAtEpochMillis = null
                    )
                )
            }
        }

        database.summaryDao().insertIgnore(
            SummaryEntity(
                id = "debug-summary-2000-01-01",
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                summaryType = SummaryType.DAILY,
                periodStartLogDate = "2000-01-01",
                periodEndLogDate = "2000-01-01",
                body = "【デモサマリー】これはサマリー表示確認用の古いサンプルです。実際のログではありません。",
                aiComment = "【デモコメント】デバッグ版でサマリーの見た目を確認するためのコメントです。",
                promptProfileId = PromptProfileId.SUMMARY_FRIENDLY_DEFAULT,
                generatedAtEpochMillis = baseTime + 10_000,
                createdAtEpochMillis = baseTime + 10_000,
                updatedAtEpochMillis = baseTime + 10_000,
                deletedAtEpochMillis = null,
                syncStatus = SyncStatus.LOCAL_ONLY
            )
        )
        database.summaryMetricDao().insertIgnore(
            SummaryMetricEntity(
                id = "debug-summary-metric-rest",
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                summaryId = "debug-summary-2000-01-01",
                metricType = MetricType.TAG_COUNT,
                label = "#サマリーサンプル",
                value = 1.0,
                createdAtEpochMillis = baseTime + 10_000,
                deletedAtEpochMillis = null
            )
        )
    }

    private suspend fun getOrCreateDailyThreadId(
        database: NikkiDatabase,
        day: DemoDay,
        baseTime: Long
    ): String {
        val existing = database.dailyThreadDao().findByLogDate(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            logDate = day.logDate,
            logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
        )

        if (existing != null) {
            return existing.id
        }

        database.dailyThreadDao().insertIgnore(
            DailyThreadEntity(
                id = day.id,
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                logDate = day.logDate,
                logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
                dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES,
                createdAtEpochMillis = baseTime,
                updatedAtEpochMillis = baseTime,
                deletedAtEpochMillis = null,
                syncStatus = SyncStatus.LOCAL_ONLY
            )
        )

        return database.dailyThreadDao().findByLogDate(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            logDate = day.logDate,
            logDateZoneId = LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID,
            dayBoundaryMinutes = LogDateDefaults.DEFAULT_DAY_BOUNDARY_MINUTES
        )?.id ?: day.id
    }

    private suspend fun getOrCreateTagId(
        database: NikkiDatabase,
        tag: DemoTag,
        baseTime: Long
    ): String {
        val existing = database.tagDao().findByOwnerIdAndName(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            name = tag.name
        )

        if (existing != null) {
            return existing.id
        }

        database.tagDao().insertIgnore(
            TagEntity(
                id = tag.id,
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                name = tag.name,
                createdAtEpochMillis = baseTime,
                updatedAtEpochMillis = baseTime,
                deletedAtEpochMillis = null,
                syncStatus = SyncStatus.LOCAL_ONLY
            )
        )

        return database.tagDao().findByOwnerIdAndName(
            ownerId = OwnerDefaults.LOCAL_OWNER_ID,
            name = tag.name
        )?.id ?: tag.id
    }

    private data class DemoDay(
        val id: String,
        val logDate: String,
        val messages: List<DemoMessage>
    )

    private data class DemoMessage(
        val id: String,
        val role: String,
        val text: String,
        val replyRequested: Boolean,
        val createdAtOffset: Long
    )

    private data class DemoTag(
        val id: String,
        val name: String,
        val messageIds: List<String>
    )
}

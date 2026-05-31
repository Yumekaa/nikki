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
        val baseTime = 1_780_208_400_000L
        val days = listOf(
            DemoDay(
                id = "debug-day-2026-05-31",
                logDate = "2026-05-31",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-05-31-1",
                        role = MessageRole.USER,
                        text = "今日は朝から少しだけ部屋を片付けた。小さいけど視界がすっきりした。",
                        replyRequested = true,
                        createdAtOffset = 500
                    ),
                    DemoMessage(
                        id = "debug-message-2026-05-31-2",
                        role = MessageRole.ASSISTANT,
                        text = "視界がすっきりした感覚は、今日のよい変化として残しておきたいですね。",
                        replyRequested = true,
                        createdAtOffset = 800
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-05-30",
                logDate = "2026-05-30",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-05-30-1",
                        role = MessageRole.USER,
                        text = "朝は少し眠かったけど、駅まで歩いたら頭が起きてきた。",
                        replyRequested = false,
                        createdAtOffset = 1_000
                    ),
                    DemoMessage(
                        id = "debug-message-2026-05-30-2",
                        role = MessageRole.USER,
                        text = "昼にカフェで作業。短い時間だけど集中できた。",
                        replyRequested = true,
                        createdAtOffset = 2_000
                    ),
                    DemoMessage(
                        id = "debug-message-2026-05-30-3",
                        role = MessageRole.ASSISTANT,
                        text = "歩いて切り替えられたことと、短時間でも集中できたことを残しておきます。",
                        replyRequested = true,
                        createdAtOffset = 3_000
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-05-29",
                logDate = "2026-05-29",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-05-29-1",
                        role = MessageRole.USER,
                        text = "夕方に少し疲れた。予定を減らしたらだいぶ楽になった。",
                        replyRequested = true,
                        createdAtOffset = 4_000
                    ),
                    DemoMessage(
                        id = "debug-message-2026-05-29-2",
                        role = MessageRole.ASSISTANT,
                        text = "予定を減らす判断ができたのは、ちゃんと自分の状態を見ていたからだと思います。",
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
            DemoTag("debug-tag-cleanup", "#片付け", listOf("debug-message-2026-05-31-1")),
            DemoTag("debug-tag-walk", "#散歩", listOf("debug-message-2026-05-30-1")),
            DemoTag("debug-tag-cafe", "#カフェ", listOf("debug-message-2026-05-30-2")),
            DemoTag("debug-tag-focus", "#集中", listOf("debug-message-2026-05-30-2")),
            DemoTag("debug-tag-rest", "#休息", listOf("debug-message-2026-05-29-1"))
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
                id = "debug-summary-2026-05-29",
                ownerId = OwnerDefaults.LOCAL_OWNER_ID,
                summaryType = SummaryType.DAILY,
                periodStartLogDate = "2026-05-29",
                periodEndLogDate = "2026-05-29",
                body = "この日は夕方に疲れを感じたが、予定を減らして回復する選択ができた。無理に進めるより、状態に合わせて調整したことが印象的。",
                aiComment = "がんばる方向だけでなく、減らす判断もちゃんと前進として残してよさそうです。",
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
                summaryId = "debug-summary-2026-05-29",
                metricType = MetricType.TAG_COUNT,
                label = "#休息",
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

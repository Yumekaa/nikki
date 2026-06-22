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
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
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
            ),
            DemoDay(
                id = "debug-day-2026-06-08",
                logDate = "2026-06-08",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-08-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】週次サマリー検証用。月曜は朝から少し眠かったけど、予定を整理した。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-08", 8, 20)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-08-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】夜に個人開発のタスクを見直した。まだ重いけど少し進めた。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-08", 22, 10)
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-06-09",
                logDate = "2026-06-09",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-09-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】火曜は仕事の連絡が多くて疲れた。昼はコンビニで済ませた。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-09", 12, 45)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-09-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】帰宅後に短く散歩したら、少し頭が静かになった。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-09", 20, 30)
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-06-10",
                logDate = "2026-06-10",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-10-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】水曜はカフェで作業した。短い時間だけど集中できた。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-10", 15, 5)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-10-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】帰りに新しいノートを買った。ちょっと気分が上がった。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-10", 18, 40)
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-06-11",
                logDate = "2026-06-11",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-11-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】木曜は雨で外に出るのが面倒だった。部屋の湿気が気になる。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-11", 9, 50)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-11-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】夜は麻婆豆腐を作った。辛さがちょうどよくて満足。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-11", 21, 15)
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-06-12",
                logDate = "2026-06-12",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-12-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】金曜はやっと一区切りついた。来週のことを考える余裕が少し出た。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-12", 19, 0)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-12-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】夜にアプリのサマリー仕様を見返した。読んで楽しい形にしたい。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-12", 23, 20)
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-06-13",
                logDate = "2026-06-13",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-13-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】土曜は昼まで寝た。疲れがたまっていた感じがする。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-13", 13, 10)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-13-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】夕方に洗濯して、部屋を少し片付けた。視界が軽くなった。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-13", 17, 35)
                    )
                )
            ),
            DemoDay(
                id = "debug-day-2026-06-14",
                logDate = "2026-06-14",
                messages = listOf(
                    DemoMessage(
                        id = "debug-message-2026-06-14-1",
                        role = MessageRole.USER,
                        text = "【デモデータ】日曜は図書館に行った。静かな場所だと考えがまとまりやすい。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-14", 11, 25)
                    ),
                    DemoMessage(
                        id = "debug-message-2026-06-14-2",
                        role = MessageRole.USER,
                        text = "【デモデータ】週の終わりに、仕事より個人開発の話をしている時間の方が楽しかった気がする。",
                        replyRequested = false,
                        createdAtOffset = 0,
                        createdAtEpochMillis = demoEpochMillis("2026-06-14", 22, 0)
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
                        createdAtEpochMillis = message.createdAtEpochMillis ?: baseTime + message.createdAtOffset,
                        updatedAtEpochMillis = message.createdAtEpochMillis ?: baseTime + message.createdAtOffset,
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
        val createdAtOffset: Long,
        val createdAtEpochMillis: Long? = null
    )

    private data class DemoTag(
        val id: String,
        val name: String,
        val messageIds: List<String>
    )

    private fun demoEpochMillis(
        logDate: String,
        hour: Int,
        minute: Int
    ): Long = LocalDate.parse(logDate)
        .atTime(LocalTime.of(hour, minute))
        .atZone(ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID))
        .toInstant()
        .toEpochMilli()
}

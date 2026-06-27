package app.lifelog.nikki.ui.preview

import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import app.lifelog.nikki.presentation.history.DateHistoryDetailUi
import app.lifelog.nikki.presentation.history.DateHistoryItemUi
import app.lifelog.nikki.presentation.summary.SummaryListItemUi
import app.lifelog.nikki.presentation.summary.SummaryMetricGroupUi
import app.lifelog.nikki.presentation.summary.SummaryMetricItemUi
import java.time.LocalDate

object NikkiPreviewData {
    val logDate: LocalDate = LocalDate.parse("2026-04-27")

    val chatMessages: List<TodayChatMessageUi> = listOf(
        TodayChatMessageUi(
            id = "message-user-1",
            role = TodayChatMessageRole.User,
            text = "朝の散歩で少し気分が軽くなった。"
        ),
        TodayChatMessageUi(
            id = "message-assistant-1",
            role = TodayChatMessageRole.Assistant,
            text = "いい始まりですね。あとで今日の小さな変化として見返せそうです。"
        )
    )

    val historyItems: List<DateHistoryItemUi> = listOf(
        DateHistoryItemUi(
            logDate = LocalDate.parse("2026-04-28"),
            previewText = "昼に少し散歩した。",
            messageCount = 2,
            tags = listOf("#散歩", "#気分")
        ),
        DateHistoryItemUi(
            logDate = logDate,
            previewText = chatMessages.first().text,
            messageCount = 1,
            tags = listOf("#朝")
        )
    )

    val historyDetail: DateHistoryDetailUi = DateHistoryDetailUi(
        logDate = historyItems.first().logDate,
        messages = listOf(
            TodayChatMessageUi(
                id = "history-user-1",
                role = TodayChatMessageRole.User,
                text = historyItems.first().previewText
            ),
            TodayChatMessageUi(
                id = "history-assistant-1",
                role = TodayChatMessageRole.Assistant,
                text = "外に出られたことを今日の小さな進展として残しておきます。"
            )
        )
    )

    val summaryItem: SummaryListItemUi = SummaryListItemUi(
        id = "summary-1",
        summaryType = "daily",
        summaryTypeLabel = "日次サマリー",
        periodStartLogDate = logDate,
        periodEndLogDate = logDate,
        aiComment = "小さな変化が残っている日です。",
        metrics = listOf(
            SummaryMetricGroupUi(
                title = "タグ",
                items = listOf(
                    SummaryMetricItemUi(label = "#散歩", valueText = "2"),
                    SummaryMetricItemUi(label = "#気分転換", valueText = "1")
                )
            )
        )
    )
}

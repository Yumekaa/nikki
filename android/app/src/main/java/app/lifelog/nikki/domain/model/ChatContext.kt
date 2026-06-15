package app.lifelog.nikki.domain.model

import java.time.LocalDate

data class ChatContext(
    val recentDailySummaries: List<ChatContextSummary> = emptyList(),
    val recentWeeklySummaries: List<ChatContextSummary> = emptyList(),
    val frequentTags: List<ChatContextTag> = emptyList()
)

data class ChatContextSummary(
    val periodStartDate: LocalDate,
    val periodEndDate: LocalDate,
    val body: String,
    val aiComment: String?
)

data class ChatContextTag(
    val name: String,
    val usageCount: Int
)

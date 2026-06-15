package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.ChatContextSummary
import app.lifelog.nikki.domain.model.ChatContextTag
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.LocalDate

class BuildChatContextUseCase(
    private val summaryRepository: SummaryRepository,
    private val tagRepository: TagRepository
) {
    suspend fun build(logDate: LocalDate): ChatContext {
        val recentDailySummaries = summaryRepository.getRecentSummariesByType(
            summaryType = SummaryType.DAILY,
            beforeLogDate = logDate,
            limit = RECENT_DAILY_SUMMARY_LIMIT
        )
        val recentWeeklySummaries = summaryRepository.getRecentSummariesByType(
            summaryType = SummaryType.WEEKLY,
            beforeLogDate = logDate,
            limit = RECENT_WEEKLY_SUMMARY_LIMIT
        )
        val frequentTags = tagRepository.getExistingTagCandidates(
            startLogDate = logDate.minusDays(TAG_LOOKBACK_DAYS),
            endLogDate = logDate.minusDays(1),
            limit = FREQUENT_TAG_LIMIT
        )

        return ChatContext(
            recentDailySummaries = recentDailySummaries.map { it.toChatContextSummary() },
            recentWeeklySummaries = recentWeeklySummaries.map { it.toChatContextSummary() },
            frequentTags = frequentTags.map {
                ChatContextTag(
                    name = it.name,
                    usageCount = it.usageCount
                )
            }
        )
    }

    private fun Summary.toChatContextSummary(): ChatContextSummary =
        ChatContextSummary(
            periodStartDate = periodStartLogDate,
            periodEndDate = periodEndLogDate,
            body = body,
            aiComment = aiComment
        )

    private companion object {
        const val RECENT_DAILY_SUMMARY_LIMIT = 3
        const val RECENT_WEEKLY_SUMMARY_LIMIT = 1
        const val TAG_LOOKBACK_DAYS = 14L
        const val FREQUENT_TAG_LIMIT = 10
    }
}

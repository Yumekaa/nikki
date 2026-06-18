package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.AiGeneratedSummary
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.Summary
import java.time.LocalDate

interface SummaryGenerationRepository {
    suspend fun generateSummary(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        messages: List<Message>,
        tags: List<SummaryGenerationTag>,
        previousSummaries: List<Summary>,
        promptProfileId: String
    ): Result<AiGeneratedSummary>
}

data class SummaryGenerationTag(
    val name: String,
    val messageIds: List<String> = emptyList()
)

package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.SummaryType
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.SummaryRepository
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.Instant
import java.time.LocalDate

class GenerateDailySummariesWithTagsUseCase(
    private val messageRepository: MessageRepository,
    private val summaryRepository: SummaryRepository,
    private val tagRepository: TagRepository,
    private val tagGenerationRepository: TagGenerationRepository?,
    private val generateDailySummaryUseCase: GenerateDailySummaryUseCase,
    private val nowProvider: () -> Instant = { Instant.now() }
) {
    suspend fun generateRecentMissingSummariesWithTags(
        limitDays: Int = DEFAULT_RECENT_MISSING_LIMIT_DAYS,
        now: Instant = nowProvider()
    ): DailySummaryWithTagsGenerationResult {
        var generatedTagCount = 0
        var generatedSummaryCount = 0

        generateDailySummaryUseCase.getRecentCompletedLogDates(
            limitDays = limitDays,
            now = now
        ).forEach { targetLogDate ->
            if (hasDailySummary(targetLogDate)) {
                return@forEach
            }

            val messages = messageRepository.getMessagesByLogDate(targetLogDate)
            if (messages.none { it.role == MessageRole.USER }) {
                return@forEach
            }

            generatedTagCount += generateTagsIfNeeded(
                targetLogDate = targetLogDate,
                messages = messages
            )

            val summary = generateDailySummaryUseCase.generateForLogDateIfNeeded(
                targetLogDate = targetLogDate,
                generatedAt = now
            )
            if (summary != null) {
                generatedSummaryCount += 1
            }
        }

        return DailySummaryWithTagsGenerationResult(
            generatedSummaryCount = generatedSummaryCount,
            generatedTagCount = generatedTagCount
        )
    }

    private suspend fun hasDailySummary(targetLogDate: LocalDate): Boolean =
        summaryRepository.getSummariesByPeriod(
            summaryType = SummaryType.DAILY,
            periodStartLogDate = targetLogDate,
            periodEndLogDate = targetLogDate
        ).isNotEmpty()

    private suspend fun generateTagsIfNeeded(
        targetLogDate: LocalDate,
        messages: List<Message>
    ): Int {
        if (tagRepository.getTagNamesByLogDate(targetLogDate).isNotEmpty()) {
            return 0
        }

        val generationRepository = tagGenerationRepository
            ?: throw IllegalStateException("Tag generation API is not configured.")
        val dailyThreadId = messages.firstOrNull()?.dailyThreadId
            ?: return 0
        val existingTags = tagRepository.getExistingTagCandidates(
            startLogDate = targetLogDate.minusDays(TAG_CANDIDATE_LOOKBACK_DAYS - 1),
            endLogDate = targetLogDate,
            limit = EXISTING_TAG_CANDIDATE_LIMIT
        )
        val generatedTags = generationRepository.generateTags(
            dailyThreadId = dailyThreadId,
            logDate = targetLogDate,
            messages = messages,
            existingTags = existingTags
        ).getOrThrow()

        tagRepository.saveGeneratedTags(generatedTags)

        return generatedTags.size
    }

    private companion object {
        const val DEFAULT_RECENT_MISSING_LIMIT_DAYS = 5
        const val TAG_CANDIDATE_LOOKBACK_DAYS = 14L
        const val EXISTING_TAG_CANDIDATE_LIMIT = 10
    }
}

data class DailySummaryWithTagsGenerationResult(
    val generatedSummaryCount: Int,
    val generatedTagCount: Int
)

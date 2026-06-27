package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.TagRepository
import app.lifelog.nikki.domain.service.LogDateCalculator
import java.time.Clock
import kotlinx.coroutines.flow.first

class GenerateRecentMissingTagsUseCase(
    private val messageRepository: MessageRepository,
    private val tagRepository: TagRepository?,
    private val generateTagsForLogDateUseCase: GenerateTagsForLogDateUseCase,
    private val clock: Clock = Clock.systemUTC()
) {
    suspend fun generate(): BulkTagGenerationResult {
        val localTags = tagRepository ?: throw TagGenerationNotConfiguredException()
        val currentLogDate = LogDateCalculator.calculateLogDate(clock.instant())
        val latestCompletedLogDate = currentLogDate.minusDays(1)
        val recentDates = (0 until BULK_TAG_GENERATION_LIMIT_DAYS)
            .map { latestCompletedLogDate.minusDays(it.toLong()) }
        val userMessageDates = messageRepository.observeMessagesForHistory()
            .first()
            .filter { it.role == MessageRole.USER }
            .map { it.logDate }
            .toSet()
        val targets = recentDates.filter {
            it in userMessageDates && localTags.getTagNamesByLogDate(it).isEmpty()
        }
        var generatedDays = 0
        var generatedTags = 0
        targets.forEach { logDate ->
            when (val result = generateTagsForLogDateUseCase.generate(logDate)) {
                is TagGenerationResult.Generated -> {
                    generatedDays++
                    generatedTags += result.tagCount
                }
                TagGenerationResult.NoTarget -> Unit
            }
        }
        return BulkTagGenerationResult(targets.size, generatedDays, generatedTags)
    }
}

data class BulkTagGenerationResult(
    val targetDayCount: Int,
    val generatedDayCount: Int,
    val generatedTagCount: Int
)

private const val BULK_TAG_GENERATION_LIMIT_DAYS = 5

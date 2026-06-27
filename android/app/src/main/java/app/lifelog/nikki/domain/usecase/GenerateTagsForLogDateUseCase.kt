package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.LocalDate

class GenerateTagsForLogDateUseCase(
    private val messageRepository: MessageRepository,
    private val tagRepository: TagRepository?,
    private val tagGenerationRepository: TagGenerationRepository?
) {
    suspend fun generate(logDate: LocalDate): TagGenerationResult {
        val messages = messageRepository.getMessagesByLogDate(logDate)
        if (messages.none { it.role == MessageRole.USER }) return TagGenerationResult.NoTarget
        val localTags = tagRepository ?: throw TagGenerationNotConfiguredException()
        val generator = tagGenerationRepository ?: throw TagGenerationNotConfiguredException()
        val dailyThreadId = messages.firstNotNullOfOrNull { it.dailyThreadId }
            ?: return TagGenerationResult.NoTarget
        val existingTags = localTags.getExistingTagCandidates(
            startLogDate = logDate.minusDays(TAG_CANDIDATE_LOOKBACK_DAYS - 1),
            endLogDate = logDate,
            limit = EXISTING_TAG_CANDIDATE_LIMIT
        )
        val generatedTags = generator.generateTags(
            dailyThreadId = dailyThreadId,
            logDate = logDate,
            messages = messages,
            existingTags = existingTags
        ).getOrThrow()
        localTags.saveGeneratedTags(generatedTags)
        return TagGenerationResult.Generated(generatedTags.size)
    }
}

sealed interface TagGenerationResult {
    data object NoTarget : TagGenerationResult
    data class Generated(val tagCount: Int) : TagGenerationResult
}

class TagGenerationNotConfiguredException :
    IllegalStateException("Tag generation repositories are not configured")

private const val TAG_CANDIDATE_LOOKBACK_DAYS = 90L
private const val EXISTING_TAG_CANDIDATE_LIMIT = 40

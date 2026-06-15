package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.PromptProfileId
import java.time.LocalDate

interface TagGenerationRepository {
    suspend fun generateTags(
        dailyThreadId: String,
        logDate: LocalDate,
        messages: List<Message>,
        existingTags: List<ExistingTagCandidate>,
        promptProfileId: String = PromptProfileId.TAG_DEFAULT
    ): Result<List<GeneratedTag>>
}

package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.AiChatReply
import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.Message
import java.time.LocalDate

interface AiChatRepository {
    suspend fun requestAssistantMessage(
        dailyThreadId: String,
        logDate: LocalDate,
        promptProfileId: String,
        systemPrompt: String,
        messages: List<Message>,
        context: ChatContext = ChatContext()
    ): Result<AiChatReply>
}

package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.repository.AiChatRepository
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.PromptProfileRepository
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.first

class SendChatMessageUseCase(
    private val messageRepository: MessageRepository,
    private val promptProfileRepository: PromptProfileRepository,
    private val aiChatRepository: AiChatRepository?,
    private val buildChatContextUseCase: BuildChatContextUseCase?,
    private val clock: Clock = Clock.systemUTC(),
    private val idProvider: () -> String = { UUID.randomUUID().toString() }
) {
    suspend fun send(
        logDate: LocalDate,
        text: String,
        replyRequested: Boolean
    ): SendChatMessageResult {
        val now = clock.instant()
        val savedMessage = messageRepository.saveMessage(
            Message(
                id = idProvider(),
                logDate = logDate,
                role = MessageRole.USER,
                text = text,
                replyRequested = replyRequested,
                source = Source.ANDROID,
                createdAt = now,
                updatedAt = now
            )
        )
        if (!replyRequested) return SendChatMessageResult.ReplySkipped

        val chatRepository = aiChatRepository
            ?: throw AiChatNotConfiguredException()
        val dailyThreadId = checkNotNull(savedMessage.dailyThreadId) {
            "Saved message has no dailyThreadId. messageId=${savedMessage.id}"
        }
        val reply = chatRepository.requestAssistantMessage(
            dailyThreadId = dailyThreadId,
            logDate = logDate,
            promptProfileId = promptProfileRepository.observeSelectedChatPromptProfileId().first(),
            systemPrompt = promptProfileRepository.observeChatSystemPrompt().first(),
            messages = messageRepository.getMessagesByLogDate(logDate),
            context = buildChatContextUseCase?.build(logDate) ?: ChatContext()
        ).getOrThrow()
        val replyTime = clock.instant()
        messageRepository.saveMessage(
            Message(
                id = reply.id,
                dailyThreadId = dailyThreadId,
                logDate = logDate,
                role = MessageRole.ASSISTANT,
                text = reply.text,
                replyRequested = false,
                source = Source.ANDROID,
                createdAt = replyTime,
                updatedAt = replyTime
            )
        )
        return SendChatMessageResult.ReplySaved
    }
}

sealed interface SendChatMessageResult {
    data object ReplySkipped : SendChatMessageResult
    data object ReplySaved : SendChatMessageResult
}

class AiChatNotConfiguredException : IllegalStateException("AI chat repository is not configured")

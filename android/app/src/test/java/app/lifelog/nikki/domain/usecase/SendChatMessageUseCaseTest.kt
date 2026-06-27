package app.lifelog.nikki.domain.usecase

import app.lifelog.nikki.domain.model.AiChatReply
import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.AiChatRepository
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.PromptProfileRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class SendChatMessageUseCaseTest {
    private val logDate = LocalDate.parse("2026-06-27")
    private val now = Instant.parse("2026-06-27T10:00:00Z")

    @Test
    fun `reply not requested saves only user message`() = runBlocking {
        val messages = FakeMessageRepositoryForSend()
        val ai = FakeAiChatRepository()
        val useCase = createUseCase(messages, ai)

        val result = useCase.send(logDate, "記録だけ", replyRequested = false)

        assertEquals(SendChatMessageResult.ReplySkipped, result)
        assertEquals(1, messages.savedMessages.size)
        assertEquals(MessageRole.USER, messages.savedMessages.single().role)
        assertEquals(0, ai.requestCount)
    }

    @Test
    fun `reply requested saves user and assistant messages`() = runBlocking {
        val messages = FakeMessageRepositoryForSend()
        val ai = FakeAiChatRepository()
        val useCase = createUseCase(messages, ai)

        val result = useCase.send(logDate, "返事して", replyRequested = true)

        assertEquals(SendChatMessageResult.ReplySaved, result)
        assertEquals(
            listOf(MessageRole.USER, MessageRole.ASSISTANT),
            messages.savedMessages.map { it.role }
        )
        assertEquals("thread-1", messages.savedMessages.last().dailyThreadId)
        assertEquals(now, messages.savedMessages.last().createdAt)
        assertEquals(1, ai.requestCount)
    }

    @Test
    fun `missing AI configuration keeps saved user message and reports error`() = runBlocking {
        val messages = FakeMessageRepositoryForSend()
        val useCase = createUseCase(messages, aiChatRepository = null)

        try {
            useCase.send(logDate, "設定前でも残す", replyRequested = true)
            fail("AiChatNotConfiguredException was not thrown")
        } catch (_: AiChatNotConfiguredException) {
            // Expected after the user message has been saved.
        }

        assertEquals(1, messages.savedMessages.size)
        assertEquals("設定前でも残す", messages.savedMessages.single().text)
    }

    private fun createUseCase(
        messageRepository: FakeMessageRepositoryForSend,
        aiChatRepository: AiChatRepository?
    ) = SendChatMessageUseCase(
        messageRepository = messageRepository,
        promptProfileRepository = FakePromptProfileRepositoryForSend(),
        aiChatRepository = aiChatRepository,
        buildChatContextUseCase = null,
        clock = Clock.fixed(now, ZoneOffset.UTC),
        idProvider = { "user-message-1" }
    )
}

private class FakeMessageRepositoryForSend : MessageRepository {
    val savedMessages = mutableListOf<Message>()

    override suspend fun saveMessage(message: Message): Message {
        val saved = if (message.role == MessageRole.USER) {
            message.copy(dailyThreadId = "thread-1")
        } else {
            message
        }
        savedMessages += saved
        return saved
    }

    override suspend fun getMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<Message> = savedMessages.filter { it.logDate == logDate }

    override suspend fun getOrCreateDailyThread(
        logDate: LocalDate,
        logDateZoneId: String,
        dayBoundaryMinutes: Int,
        ownerId: String
    ): DailyThread = error("Not used")

    override suspend fun getMessagesByDailyThreadId(dailyThreadId: String): List<Message> =
        savedMessages.filter { it.dailyThreadId == dailyThreadId }

    override fun observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>> =
        flowOf(emptyList())

    override fun observeMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): Flow<List<Message>> = flowOf(emptyList())

    override fun observeMessagesForHistory(ownerId: String): Flow<List<Message>> =
        flowOf(savedMessages)

    override suspend fun getMessagesByLogDateRange(
        start: LocalDate,
        endInclusive: LocalDate,
        ownerId: String
    ): List<Message> = emptyList()
}

private class FakePromptProfileRepositoryForSend : PromptProfileRepository {
    override fun observeSelectedChatPromptProfileId(): Flow<String> =
        flowOf("chat-friendly-default")

    override fun observeChatSystemPrompt(): Flow<String> = flowOf("system prompt")

    override suspend fun saveSelectedChatPromptProfileId(promptProfileId: String) = Unit

    override suspend fun saveChatSystemPrompt(systemPrompt: String) = Unit
}

private class FakeAiChatRepository : AiChatRepository {
    var requestCount = 0
        private set

    override suspend fun requestAssistantMessage(
        dailyThreadId: String,
        logDate: LocalDate,
        promptProfileId: String,
        systemPrompt: String,
        messages: List<Message>,
        context: ChatContext
    ): Result<AiChatReply> {
        requestCount++
        return Result.success(
            AiChatReply(
                id = "assistant-message-1",
                text = "返事",
                createdAt = Instant.EPOCH
            )
        )
    }
}

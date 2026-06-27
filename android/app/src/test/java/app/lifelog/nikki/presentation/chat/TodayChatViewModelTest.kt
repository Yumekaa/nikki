package app.lifelog.nikki.presentation.chat

import android.os.Looper
import app.lifelog.nikki.domain.model.DailyThread
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.MessageRepository
import app.lifelog.nikki.domain.repository.PromptProfileRepository
import app.lifelog.nikki.domain.usecase.SendChatMessageUseCase
import app.lifelog.nikki.presentation.OperationState
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class TodayChatViewModelTest {
    @Test
    fun `before four AM uses previous calendar date as log date`() {
        val viewModel = createViewModel(Instant.parse("2026-04-26T18:59:00Z"))

        assertEquals(LocalDate.parse("2026-04-26"), viewModel.uiState.value.logDate)
    }

    @Test
    fun `at four AM uses current calendar date as log date`() {
        val viewModel = createViewModel(Instant.parse("2026-04-26T19:00:00Z"))

        assertEquals(LocalDate.parse("2026-04-27"), viewModel.uiState.value.logDate)
    }

    @Test
    fun `missing AI configuration exposes error after saving user message`() {
        val messages = FakeMessageRepositoryForTodayViewModel()
        val viewModel = createViewModel(
            instant = Instant.parse("2026-04-26T19:00:00Z"),
            messages = messages
        )

        viewModel.onInputTextChange("接続前のログ")
        viewModel.onSendClick()
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(1, messages.savedMessages.size)
        assertEquals("接続前のログ", messages.savedMessages.single().text)
        assertTrue(viewModel.uiState.value.sendOperation is OperationState.Error)
        assertEquals("", viewModel.uiState.value.inputText)
    }

    private fun createViewModel(
        instant: Instant,
        messages: FakeMessageRepositoryForTodayViewModel =
            FakeMessageRepositoryForTodayViewModel()
    ): TodayChatViewModel {
        val clock = Clock.fixed(instant, ZoneOffset.UTC)
        return TodayChatViewModel(
            messageRepository = messages,
            sendChatMessageUseCase = SendChatMessageUseCase(
                messageRepository = messages,
                promptProfileRepository = FakePromptProfileRepositoryForTodayViewModel(),
                aiChatRepository = null,
                buildChatContextUseCase = null,
                clock = clock,
                idProvider = { "message-1" }
            ),
            clock = clock
        )
    }
}

private class FakeMessageRepositoryForTodayViewModel : MessageRepository {
    val savedMessages = mutableListOf<Message>()
    private val observedMessages = MutableStateFlow<List<Message>>(emptyList())

    override suspend fun saveMessage(message: Message): Message {
        val saved = message.copy(dailyThreadId = "thread-1")
        savedMessages += saved
        observedMessages.value = savedMessages.toList()
        return saved
    }

    override fun observeMessagesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): Flow<List<Message>> = observedMessages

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
        emptyList()

    override fun observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>> =
        flowOf(emptyList())

    override fun observeMessagesForHistory(ownerId: String): Flow<List<Message>> =
        observedMessages

    override suspend fun getMessagesByLogDateRange(
        start: LocalDate,
        endInclusive: LocalDate,
        ownerId: String
    ): List<Message> = emptyList()
}

private class FakePromptProfileRepositoryForTodayViewModel : PromptProfileRepository {
    override fun observeSelectedChatPromptProfileId(): Flow<String> = flowOf("profile")

    override fun observeChatSystemPrompt(): Flow<String> = flowOf("prompt")

    override suspend fun saveSelectedChatPromptProfileId(promptProfileId: String) = Unit

    override suspend fun saveChatSystemPrompt(systemPrompt: String) = Unit
}

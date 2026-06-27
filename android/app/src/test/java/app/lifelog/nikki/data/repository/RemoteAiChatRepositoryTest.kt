package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.remote.HttpResponse
import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.ChatContextSummary
import app.lifelog.nikki.domain.model.ChatContextTag
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.Source
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RemoteAiChatRepositoryTest {
    @Test
    fun requestAssistantMessage_postsChatRequestAndParsesResponse() = runBlocking {
        val transport = FakeHttpTransport(
            response = HttpResponse(
                statusCode = 200,
                body = """
                    {
                      "message": {
                        "id": "assistant-id",
                        "role": "assistant",
                        "text": "それはいい日だね。",
                        "createdAt": "2026-04-26T13:30:05Z"
                      }
                    }
                """.trimIndent()
            )
        )
        val repository = RemoteAiChatRepository(
            baseUrl = "https://example.com/",
            httpTransport = transport,
            requestIdProvider = { "request-id" }
        )

        val result = repository.requestAssistantMessage(
            dailyThreadId = "daily-thread-id",
            logDate = LocalDate.parse("2026-04-26"),
            promptProfileId = "chat-calm-listener",
            systemPrompt = "カスタム基本方針",
            messages = listOf(createMessage()),
            context = ChatContext(
                recentDailySummaries = listOf(
                    ChatContextSummary(
                        periodStartDate = LocalDate.parse("2026-04-25"),
                        periodEndDate = LocalDate.parse("2026-04-25"),
                        aiComment = "少し前進した日です。"
                    )
                ),
                recentWeeklySummaries = emptyList(),
                frequentTags = listOf(
                    ChatContextTag(
                        name = "#個人開発",
                        usageCount = 3
                    )
                )
            )
        )

        assertTrue(result.isSuccess)
        assertEquals("https://example.com/ai/chat", transport.postedUrl)
        val requestBody = JSONObject(requireNotNull(transport.postedBody))
        assertEquals("request-id", requestBody.getString("requestId"))
        assertEquals("daily-thread-id", requestBody.getString("dailyThreadId"))
        assertEquals("2026-04-26", requestBody.getString("logDate"))
        assertEquals("Asia/Tokyo", requestBody.getString("timezone"))
        assertEquals("chat-calm-listener", requestBody.getString("promptProfileId"))
        assertEquals("カスタム基本方針", requestBody.getString("systemPrompt"))
        assertEquals("message-id", requestBody.getJSONArray("messages").getJSONObject(0).getString("id"))
        assertEquals("user", requestBody.getJSONArray("messages").getJSONObject(0).getString("role"))
        val context = requestBody.getJSONObject("context")
        assertEquals(
            "2026-04-25",
            context.getJSONArray("recentDailySummaries").getJSONObject(0).getString("periodStartDate")
        )
        assertEquals(
            "#個人開発",
            context.getJSONArray("frequentTags").getJSONObject(0).getString("name")
        )
        assertEquals("assistant-id", result.getOrThrow().id)
        assertEquals("それはいい日だね。", result.getOrThrow().text)
    }

    @Test
    fun requestAssistantMessage_omitsNullAiCommentInContext() = runBlocking {
        val transport = FakeHttpTransport(
            response = HttpResponse(
                statusCode = 200,
                body = """
                    {
                      "message": {
                        "id": "assistant-id",
                        "role": "assistant",
                        "text": "残しておくの、いいですね。",
                        "createdAt": "2026-04-26T13:30:05Z"
                      }
                    }
                """.trimIndent()
            )
        )
        val repository = RemoteAiChatRepository(
            baseUrl = "https://example.com/",
            httpTransport = transport,
            requestIdProvider = { "request-id" }
        )

        val result = repository.requestAssistantMessage(
            dailyThreadId = "daily-thread-id",
            logDate = LocalDate.parse("2026-04-26"),
            promptProfileId = "chat-calm-listener",
            systemPrompt = "カスタム基本方針",
            messages = listOf(createMessage()),
            context = ChatContext(
                recentDailySummaries = listOf(
                    ChatContextSummary(
                        periodStartDate = LocalDate.parse("2026-04-25"),
                        periodEndDate = LocalDate.parse("2026-04-25"),
                        aiComment = null
                    )
                )
            )
        )

        assertTrue(result.isSuccess)
        val requestBody = JSONObject(requireNotNull(transport.postedBody))
        val summary = requestBody
            .getJSONObject("context")
            .getJSONArray("recentDailySummaries")
            .getJSONObject(0)
        assertTrue(!summary.has("aiComment"))
    }

    @Test
    fun requestAssistantMessage_returnsFailureForErrorStatus() = runBlocking {
        val repository = RemoteAiChatRepository(
            baseUrl = "https://example.com",
            httpTransport = FakeHttpTransport(
                response = HttpResponse(
                    statusCode = 500,
                    body = "{}"
                )
            )
        )

        val result = repository.requestAssistantMessage(
            dailyThreadId = "daily-thread-id",
            logDate = LocalDate.parse("2026-04-26"),
            promptProfileId = "chat-friendly-default",
            systemPrompt = "カスタム基本方針",
            messages = listOf(createMessage())
        )

        assertTrue(result.isFailure)
    }

    private fun createMessage(): Message = Message(
        id = "message-id",
        dailyThreadId = "daily-thread-id",
        logDate = LocalDate.parse("2026-04-26"),
        role = MessageRole.USER,
        text = "今日飲んだフラペチーノが美味しかった",
        replyRequested = true,
        source = Source.ANDROID,
        createdAt = Instant.parse("2026-04-26T13:30:00Z"),
        updatedAt = Instant.parse("2026-04-26T13:30:00Z")
    )
}

private class FakeHttpTransport(
    private val response: HttpResponse
) : HttpTransport {
    var postedUrl: String? = null
        private set
    var postedBody: String? = null
        private set

    override suspend fun postJson(
        url: String,
        body: String
    ): HttpResponse {
        postedUrl = url
        postedBody = body
        return response
    }
}

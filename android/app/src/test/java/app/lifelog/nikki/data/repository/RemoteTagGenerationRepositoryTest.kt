package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.remote.HttpResponse
import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.domain.model.ExistingTagCandidate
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
class RemoteTagGenerationRepositoryTest {
    @Test
    fun generateTags_postsTagRequestAndParsesResponse() = runBlocking {
        val transport = FakeTagHttpTransport(
            response = HttpResponse(
                statusCode = 200,
                body = """
                    {
                      "tags": [
                        {
                          "name": "#個人開発",
                          "normalizedName": "個人開発",
                          "messageIds": ["message-id"],
                          "confidence": 0.91
                        }
                      ]
                    }
                """.trimIndent()
            )
        )
        val repository = RemoteTagGenerationRepository(
            baseUrl = "https://example.com/",
            httpTransport = transport,
            requestIdProvider = { "request-id" }
        )

        val result = repository.generateTags(
            dailyThreadId = "daily-thread-id",
            logDate = LocalDate.parse("2026-04-26"),
            messages = listOf(createMessage()),
            existingTags = listOf(
                ExistingTagCandidate(
                    name = "#AWS",
                    normalizedName = "AWS",
                    usageCount = 3,
                    lastUsedLogDate = LocalDate.parse("2026-04-25")
                )
            )
        )

        assertTrue(result.isSuccess)
        assertEquals("https://example.com/ai/tags", transport.postedUrl)
        val requestBody = JSONObject(requireNotNull(transport.postedBody))
        assertEquals("request-id", requestBody.getString("requestId"))
        assertEquals("daily-thread-id", requestBody.getString("dailyThreadId"))
        assertEquals("2026-04-26", requestBody.getString("logDate"))
        assertEquals("Asia/Tokyo", requestBody.getString("timezone"))
        assertEquals("tag-default", requestBody.getString("promptProfileId"))
        assertEquals("message-id", requestBody.getJSONArray("messages").getJSONObject(0).getString("id"))
        assertEquals("#AWS", requestBody.getJSONArray("existingTags").getJSONObject(0).getString("name"))
        assertEquals(3, requestBody.getJSONArray("existingTags").getJSONObject(0).getInt("usageCount"))
        assertEquals("#個人開発", result.getOrThrow().single().name)
        assertEquals(listOf("message-id"), result.getOrThrow().single().messageIds)
    }

    @Test
    fun generateTags_returnsFailureForErrorStatus() = runBlocking {
        val repository = RemoteTagGenerationRepository(
            baseUrl = "https://example.com",
            httpTransport = FakeTagHttpTransport(
                response = HttpResponse(
                    statusCode = 500,
                    body = "{}"
                )
            )
        )

        val result = repository.generateTags(
            dailyThreadId = "daily-thread-id",
            logDate = LocalDate.parse("2026-04-26"),
            messages = listOf(createMessage()),
            existingTags = emptyList()
        )

        assertTrue(result.isFailure)
    }

    private fun createMessage(): Message = Message(
        id = "message-id",
        dailyThreadId = "daily-thread-id",
        logDate = LocalDate.parse("2026-04-26"),
        role = MessageRole.USER,
        text = "今日はタグ生成を試した",
        replyRequested = true,
        source = Source.ANDROID,
        createdAt = Instant.parse("2026-04-26T13:30:00Z"),
        updatedAt = Instant.parse("2026-04-26T13:30:00Z")
    )
}

private class FakeTagHttpTransport(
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

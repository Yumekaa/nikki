package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.remote.HttpResponse
import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.model.Source
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.model.SummaryType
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
class RemoteSummaryGenerationRepositoryTest {
    @Test
    fun generateSummary_omitsNullAiCommentInPreviousSummaries() = runBlocking {
        val transport = FakeSummaryHttpTransport(
            response = HttpResponse(
                statusCode = 200,
                body = """
                    {
                      "summary": {
                        "aiComment": "今日の発見をまとめました。",
                        "metrics": [],
                        "sections": [
                          {
                            "sectionType": "daily_discovery",
                            "title": "今日の発見",
                            "body": "短いログの中にも変化がありました。",
                            "sourceMessageIds": ["message-id"],
                            "rank": 1
                          }
                        ],
                        "generatedAt": "2026-04-26T13:30:05Z"
                      }
                    }
                """.trimIndent()
            )
        )
        val repository = RemoteSummaryGenerationRepository(
            baseUrl = "https://example.com/",
            httpTransport = transport,
            requestIdProvider = { "request-id" }
        )

        val result = repository.generateSummary(
            summaryType = SummaryType.DAILY,
            periodStartLogDate = LocalDate.parse("2026-04-26"),
            periodEndLogDate = LocalDate.parse("2026-04-26"),
            messages = listOf(createMessage()),
            tags = emptyList(),
            previousSummaries = listOf(createSummary(aiComment = null)),
            promptProfileId = "summary-friendly-default"
        )

        assertTrue(result.isSuccess)
        assertEquals("https://example.com/ai/summaries", transport.postedUrl)
        val previousSummary = JSONObject(requireNotNull(transport.postedBody))
            .getJSONObject("context")
            .getJSONArray("previousSummaries")
            .getJSONObject(0)
        assertTrue(!previousSummary.has("aiComment"))
    }

    private fun createMessage(): Message = Message(
        id = "message-id",
        dailyThreadId = "daily-thread-id",
        logDate = LocalDate.parse("2026-04-26"),
        role = MessageRole.USER,
        text = "今日は少しだけ進めた",
        replyRequested = true,
        source = Source.ANDROID,
        createdAt = Instant.parse("2026-04-26T13:30:00Z"),
        updatedAt = Instant.parse("2026-04-26T13:30:00Z")
    )

    private fun createSummary(aiComment: String?): Summary = Summary(
        id = "summary-id",
        summaryType = SummaryType.DAILY,
        periodStartLogDate = LocalDate.parse("2026-04-25"),
        periodEndLogDate = LocalDate.parse("2026-04-25"),
        aiComment = aiComment,
        promptProfileId = "summary-friendly-default",
        generatedAt = Instant.parse("2026-04-25T13:30:00Z"),
        createdAt = Instant.parse("2026-04-25T13:30:00Z"),
        updatedAt = Instant.parse("2026-04-25T13:30:00Z")
    )
}

private class FakeSummaryHttpTransport(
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

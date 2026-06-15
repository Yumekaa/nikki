package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.data.remote.UrlConnectionHttpTransport
import app.lifelog.nikki.domain.model.AiChatReply
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.MessageRole
import app.lifelog.nikki.domain.repository.AiChatRepository
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

class RemoteAiChatRepository(
    baseUrl: String,
    private val httpTransport: HttpTransport = UrlConnectionHttpTransport(),
    private val requestIdProvider: () -> String = { UUID.randomUUID().toString() }
) : AiChatRepository {
    private val chatEndpointUrl = "${baseUrl.trimEnd('/')}/ai/chat"

    override suspend fun requestAssistantMessage(
        dailyThreadId: String,
        logDate: LocalDate,
        promptProfileId: String,
        systemPrompt: String,
        messages: List<Message>
    ): Result<AiChatReply> = runCatching {
        val response = httpTransport.postJson(
            url = chatEndpointUrl,
            body = buildRequestBody(
                dailyThreadId = dailyThreadId,
                logDate = logDate,
                promptProfileId = promptProfileId,
                systemPrompt = systemPrompt,
                messages = messages
            )
        )

        if (response.statusCode !in 200..299) {
            throw IllegalStateException("Chat API returned ${response.statusCode}.")
        }

        parseAssistantMessage(response.body)
    }

    private fun buildRequestBody(
        dailyThreadId: String,
        logDate: LocalDate,
        promptProfileId: String,
        systemPrompt: String,
        messages: List<Message>
    ): String = JSONObject()
        .put("requestId", requestIdProvider())
        .put("dailyThreadId", dailyThreadId)
        .put("logDate", logDate.toString())
        .put("timezone", LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID)
        .put("promptProfileId", promptProfileId)
        .put("systemPrompt", systemPrompt)
        .put(
            "messages",
            JSONArray(
                messages.map { message ->
                    JSONObject()
                        .put("id", message.id)
                        .put("role", message.role)
                        .put("text", message.text)
                        .put("createdAt", message.createdAt.toString())
                }
            )
        )
        .toString()

    private fun parseAssistantMessage(body: String): AiChatReply {
        val message = JSONObject(body).getJSONObject("message")
        val role = message.getString("role")

        if (role != MessageRole.ASSISTANT) {
            throw IllegalStateException("Chat API returned non-assistant message.")
        }

        return AiChatReply(
            id = message.getString("id"),
            text = message.getString("text"),
            createdAt = Instant.parse(message.getString("createdAt"))
        )
    }
}

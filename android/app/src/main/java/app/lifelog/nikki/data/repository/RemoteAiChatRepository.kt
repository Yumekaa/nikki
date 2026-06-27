package app.lifelog.nikki.data.repository

import android.util.Log
import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.data.remote.UrlConnectionHttpTransport
import app.lifelog.nikki.domain.model.AiChatReply
import app.lifelog.nikki.domain.model.ChatContext
import app.lifelog.nikki.domain.model.ChatContextSummary
import app.lifelog.nikki.domain.model.ChatContextTag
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
        messages: List<Message>,
        context: ChatContext
    ): Result<AiChatReply> {
        val requestBody = buildRequestBody(
            dailyThreadId = dailyThreadId,
            logDate = logDate,
            promptProfileId = promptProfileId,
            systemPrompt = systemPrompt,
            messages = messages,
            context = context
        )

        return runCatching {
            val response = httpTransport.postJson(
                url = chatEndpointUrl,
                body = requestBody
            )

            if (response.statusCode !in 200..299) {
                Log.e(
                    TAG,
                    "Chat API returned ${response.statusCode}. body=${response.body.take(MAX_LOG_BODY_LENGTH)} " +
                        "requestDiagnostics=${createRequestDiagnostics(systemPrompt, messages, context)}"
                )
                throw IllegalStateException("Chat API returned ${response.statusCode}.")
            }

            parseAssistantMessage(response.body)
        }.onFailure { error ->
            Log.e(
                TAG,
                "Chat API request failed. url=$chatEndpointUrl messageCount=${messages.size}",
                error
            )
        }
    }

    private fun buildRequestBody(
        dailyThreadId: String,
        logDate: LocalDate,
        promptProfileId: String,
        systemPrompt: String,
        messages: List<Message>,
        context: ChatContext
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
        .put("context", context.toJson())
        .toString()

    private fun ChatContext.toJson(): JSONObject = JSONObject()
        .put(
            "recentDailySummaries",
            JSONArray(recentDailySummaries.map { it.toJson() })
        )
        .put(
            "recentWeeklySummaries",
            JSONArray(recentWeeklySummaries.map { it.toJson() })
        )
        .put(
            "frequentTags",
            JSONArray(frequentTags.map { it.toJson() })
        )

    private fun ChatContextSummary.toJson(): JSONObject = JSONObject()
        .put("periodStartDate", periodStartDate.toString())
        .put("periodEndDate", periodEndDate.toString())
        .putOptionalString("aiComment", aiComment)

    private fun ChatContextTag.toJson(): JSONObject = JSONObject()
        .put("name", name)
        .put("usageCount", usageCount)

    private fun createRequestDiagnostics(
        systemPrompt: String,
        messages: List<Message>,
        context: ChatContext
    ): String = listOf(
        "systemPromptLength=${systemPrompt.length}",
        "messages=${messages.size}",
        "emptyMessageTexts=${messages.count { it.text.isBlank() }}",
        "roles=${messages.groupingBy { it.role }.eachCount()}",
        "recentDailySummaries=${context.recentDailySummaries.size}",
        "recentWeeklySummaries=${context.recentWeeklySummaries.size}",
        "frequentTags=${context.frequentTags.size}",
        "dailyAiCommentLengths=${context.recentDailySummaries.map { it.aiComment?.length }}",
        "weeklyAiCommentLengths=${context.recentWeeklySummaries.map { it.aiComment?.length }}",
        "invalidTagUsageCounts=${context.frequentTags.count { it.usageCount < 0 }}"
    ).joinToString(prefix = "{", postfix = "}")

    private fun JSONObject.putOptionalString(key: String, value: String?): JSONObject {
        val normalizedValue = value?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedValue != null) {
            put(key, normalizedValue)
        }
        return this
    }

    private companion object {
        const val TAG = "NikkiChatApi"
        const val MAX_LOG_BODY_LENGTH = 2_000
    }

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

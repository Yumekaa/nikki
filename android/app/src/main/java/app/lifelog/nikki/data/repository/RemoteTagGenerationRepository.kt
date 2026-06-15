package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.data.remote.UrlConnectionHttpTransport
import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.repository.TagGenerationRepository
import java.time.LocalDate
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

class RemoteTagGenerationRepository(
    baseUrl: String,
    private val httpTransport: HttpTransport = UrlConnectionHttpTransport(),
    private val requestIdProvider: () -> String = { UUID.randomUUID().toString() }
) : TagGenerationRepository {
    private val tagsEndpointUrl = "${baseUrl.trimEnd('/')}/ai/tags"

    override suspend fun generateTags(
        dailyThreadId: String,
        logDate: LocalDate,
        messages: List<Message>,
        existingTags: List<ExistingTagCandidate>,
        promptProfileId: String
    ): Result<List<GeneratedTag>> = runCatching {
        val response = httpTransport.postJson(
            url = tagsEndpointUrl,
            body = buildRequestBody(
                dailyThreadId = dailyThreadId,
                logDate = logDate,
                messages = messages,
                existingTags = existingTags,
                promptProfileId = promptProfileId
            )
        )

        if (response.statusCode !in 200..299) {
            throw IllegalStateException("Tags API returned ${response.statusCode}.")
        }

        parseTags(response.body)
    }

    private fun buildRequestBody(
        dailyThreadId: String,
        logDate: LocalDate,
        messages: List<Message>,
        existingTags: List<ExistingTagCandidate>,
        promptProfileId: String
    ): String = JSONObject()
        .put("requestId", requestIdProvider())
        .put("dailyThreadId", dailyThreadId)
        .put("logDate", logDate.toString())
        .put("timezone", LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID)
        .put("promptProfileId", promptProfileId)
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
        .put(
            "existingTags",
            JSONArray(
                existingTags.map { tag ->
                    JSONObject()
                        .put("name", tag.name)
                        .put("normalizedName", tag.normalizedName)
                        .put("usageCount", tag.usageCount)
                        .put("lastUsedLogDate", tag.lastUsedLogDate?.toString())
                }
            )
        )
        .toString()

    private fun parseTags(body: String): List<GeneratedTag> {
        val tags = JSONObject(body).getJSONArray("tags")

        return (0 until tags.length()).map { index ->
            val tag = tags.getJSONObject(index)
            GeneratedTag(
                name = tag.getString("name"),
                normalizedName = tag.getString("normalizedName"),
                messageIds = tag.getJSONArray("messageIds").let { messageIds ->
                    (0 until messageIds.length()).map { messageIds.getString(it) }
                },
                confidence = tag.getDouble("confidence")
            )
        }
    }
}

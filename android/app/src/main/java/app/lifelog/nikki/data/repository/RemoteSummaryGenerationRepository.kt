package app.lifelog.nikki.data.repository

import android.util.Log
import app.lifelog.nikki.data.remote.HttpTransport
import app.lifelog.nikki.data.remote.UrlConnectionHttpTransport
import app.lifelog.nikki.domain.model.AiGeneratedSummary
import app.lifelog.nikki.domain.model.AiGeneratedSummaryMetric
import app.lifelog.nikki.domain.model.AiGeneratedSummarySection
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.domain.model.Message
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.repository.SummaryGenerationRepository
import app.lifelog.nikki.domain.repository.SummaryGenerationTag
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

class RemoteSummaryGenerationRepository(
    baseUrl: String,
    private val httpTransport: HttpTransport = UrlConnectionHttpTransport(),
    private val requestIdProvider: () -> String = { UUID.randomUUID().toString() }
) : SummaryGenerationRepository {
    private val summariesEndpointUrl = "${baseUrl.trimEnd('/')}/ai/summaries"

    override suspend fun generateSummary(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        messages: List<Message>,
        tags: List<SummaryGenerationTag>,
        previousSummaries: List<Summary>,
        promptProfileId: String
    ): Result<AiGeneratedSummary> {
        val requestBody = buildRequestBody(
            summaryType = summaryType,
            periodStartLogDate = periodStartLogDate,
            periodEndLogDate = periodEndLogDate,
            messages = messages,
            tags = tags,
            previousSummaries = previousSummaries,
            promptProfileId = promptProfileId
        )

        return runCatching {
            val response = httpTransport.postJson(
                url = summariesEndpointUrl,
                body = requestBody
            )

            if (response.statusCode !in 200..299) {
                Log.e(
                    TAG,
                    "Summaries API returned ${response.statusCode}. body=${response.body.take(MAX_LOG_BODY_LENGTH)} " +
                        "requestDiagnostics=${createRequestDiagnostics(summaryType, periodStartLogDate, periodEndLogDate, messages, tags, previousSummaries)}"
                )
                throw IllegalStateException("Summaries API returned ${response.statusCode}.")
            }

            parseSummary(response.body)
        }.onFailure { error ->
            Log.e(
                TAG,
                "Summaries API request failed. url=$summariesEndpointUrl " +
                    "summaryType=$summaryType period=$periodStartLogDate..$periodEndLogDate " +
                    "messageCount=${messages.size} tagCount=${tags.size}",
                error
            )
        }
    }

    private fun buildRequestBody(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        messages: List<Message>,
        tags: List<SummaryGenerationTag>,
        previousSummaries: List<Summary>,
        promptProfileId: String
    ): String = JSONObject()
        .put("requestId", requestIdProvider())
        .put("summaryType", summaryType)
        .put("periodStartDate", periodStartLogDate.toString())
        .put("periodEndDate", periodEndLogDate.toString())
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
                        .put("logDate", message.logDate.toString())
                }
            )
        )
        .put(
            "tags",
            JSONArray(
                tags.map { tag ->
                    JSONObject()
                        .put("name", tag.name)
                        .put("messageIds", JSONArray(tag.messageIds))
                }
            )
        )
        .put(
            "context",
            JSONObject()
                .put(
                    "previousSummaries",
                    JSONArray(previousSummaries.map { it.toJson() })
                )
        )
        .toString()

    private fun Summary.toJson(): JSONObject = JSONObject()
        .put("summaryType", summaryType)
        .put("periodStartDate", periodStartLogDate.toString())
        .put("periodEndDate", periodEndLogDate.toString())
        .putOptionalString("aiComment", aiComment)

    private fun JSONObject.putOptionalString(key: String, value: String?): JSONObject {
        val normalizedValue = value?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedValue != null) {
            put(key, normalizedValue)
        }
        return this
    }

    private fun createRequestDiagnostics(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        messages: List<Message>,
        tags: List<SummaryGenerationTag>,
        previousSummaries: List<Summary>
    ): String = listOf(
        "summaryType=$summaryType",
        "period=$periodStartLogDate..$periodEndLogDate",
        "messages=${messages.size}",
        "emptyMessageTexts=${messages.count { it.text.isBlank() }}",
        "roles=${messages.groupingBy { it.role }.eachCount()}",
        "tags=${tags.size}",
        "tagNames=${tags.map { it.name }}",
        "previousSummaries=${previousSummaries.size}",
        "previousSummaryTypes=${previousSummaries.map { it.summaryType }}",
        "previousAiCommentLengths=${previousSummaries.map { it.aiComment?.length }}"
    ).joinToString(prefix = "{", postfix = "}")

    private companion object {
        const val TAG = "NikkiSummaryApi"
        const val MAX_LOG_BODY_LENGTH = 2_000
    }

    private fun parseSummary(body: String): AiGeneratedSummary {
        val summary = JSONObject(body).getJSONObject("summary")

        return AiGeneratedSummary(
            aiComment = summary.getString("aiComment"),
            metrics = summary.optJSONArray("metrics").toMetrics(),
            sections = summary.getJSONArray("sections").toSections(),
            generatedAt = Instant.parse(summary.getString("generatedAt"))
        )
    }

    private fun JSONArray?.toMetrics(): List<AiGeneratedSummaryMetric> {
        if (this == null) {
            return emptyList()
        }

        return (0 until length()).map { index ->
            val metric = getJSONObject(index)
            AiGeneratedSummaryMetric(
                metricType = metric.getString("metricType"),
                label = metric.getString("label"),
                value = metric.getDouble("value"),
                rank = metric.getInt("rank")
            )
        }
    }

    private fun JSONArray.toSections(): List<AiGeneratedSummarySection> =
        (0 until length()).map { index ->
            val section = getJSONObject(index)
            AiGeneratedSummarySection(
                sectionType = section.getString("sectionType"),
                title = section.getString("title"),
                body = section.getString("body"),
                sourceMessageIds = section.getJSONArray("sourceMessageIds").let { ids ->
                    (0 until ids.length()).map { ids.getString(it) }
                },
                rank = section.getInt("rank")
            )
        }
}

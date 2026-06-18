package app.lifelog.nikki.data.repository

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
    ): Result<AiGeneratedSummary> = runCatching {
        val response = httpTransport.postJson(
            url = summariesEndpointUrl,
            body = buildRequestBody(
                summaryType = summaryType,
                periodStartLogDate = periodStartLogDate,
                periodEndLogDate = periodEndLogDate,
                messages = messages,
                tags = tags,
                previousSummaries = previousSummaries,
                promptProfileId = promptProfileId
            )
        )

        if (response.statusCode !in 200..299) {
            throw IllegalStateException("Summaries API returned ${response.statusCode}.")
        }

        parseSummary(response.body)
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
        .put("body", body)
        .put("aiComment", aiComment)

    private fun parseSummary(body: String): AiGeneratedSummary {
        val summary = JSONObject(body).getJSONObject("summary")

        return AiGeneratedSummary(
            title = summary.getString("title"),
            body = summary.getString("body"),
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

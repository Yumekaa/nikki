package app.lifelog.nikki.domain.model

import java.time.Instant

data class AiGeneratedSummary(
    val title: String,
    val body: String,
    val aiComment: String,
    val metrics: List<AiGeneratedSummaryMetric>,
    val sections: List<AiGeneratedSummarySection>,
    val generatedAt: Instant
)

data class AiGeneratedSummaryMetric(
    val metricType: String,
    val label: String,
    val value: Double,
    val rank: Int
)

data class AiGeneratedSummarySection(
    val sectionType: String,
    val title: String,
    val body: String,
    val sourceMessageIds: List<String>,
    val rank: Int
)

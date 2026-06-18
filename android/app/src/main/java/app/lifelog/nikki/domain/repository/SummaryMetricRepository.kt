package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.SummaryMetric

interface SummaryMetricRepository {
    suspend fun saveSummaryMetrics(metrics: List<SummaryMetric>)

    suspend fun getMetricsBySummaryId(summaryId: String): List<SummaryMetric>
}

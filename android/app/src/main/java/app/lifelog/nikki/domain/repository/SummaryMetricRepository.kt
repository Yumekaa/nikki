package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.SummaryMetric

interface SummaryMetricRepository {
    suspend fun getMetricsBySummaryId(summaryId: String): List<SummaryMetric>
}

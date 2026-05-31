package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.local.dao.SummaryMetricDao
import app.lifelog.nikki.data.mapper.toDomain
import app.lifelog.nikki.domain.model.SummaryMetric
import app.lifelog.nikki.domain.repository.SummaryMetricRepository

class RoomSummaryMetricRepository(
    private val summaryMetricDao: SummaryMetricDao
) : SummaryMetricRepository {
    override suspend fun getMetricsBySummaryId(summaryId: String): List<SummaryMetric> =
        summaryMetricDao.findBySummaryId(summaryId).map { it.toDomain() }
}

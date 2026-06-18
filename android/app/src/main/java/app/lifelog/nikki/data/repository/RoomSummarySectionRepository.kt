package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.local.dao.SummarySectionDao
import app.lifelog.nikki.data.mapper.toDomain
import app.lifelog.nikki.data.mapper.toEntity
import app.lifelog.nikki.domain.model.SummarySection
import app.lifelog.nikki.domain.repository.SummarySectionRepository

class RoomSummarySectionRepository(
    private val summarySectionDao: SummarySectionDao
) : SummarySectionRepository {
    override suspend fun saveSummarySections(sections: List<SummarySection>) {
        sections.forEach { section ->
            summarySectionDao.insertIgnore(section.toEntity())
        }
    }

    override suspend fun getSectionsBySummaryId(summaryId: String): List<SummarySection> =
        summarySectionDao.findBySummaryId(summaryId).map { it.toDomain() }
}

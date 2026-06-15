package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.local.dao.SummaryDao
import app.lifelog.nikki.data.mapper.toDomain
import app.lifelog.nikki.data.mapper.toEntity
import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.Summary
import app.lifelog.nikki.domain.repository.SummaryRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSummaryRepository(
    private val summaryDao: SummaryDao
) : SummaryRepository {
    override suspend fun saveSummary(summary: Summary): Summary {
        summaryDao.insert(summary.toEntity())
        return summary
    }

    override suspend fun getSummariesByPeriod(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        ownerId: String
    ): List<Summary> = summaryDao.findByPeriod(
        ownerId = ownerId,
        summaryType = summaryType,
        periodStartLogDate = periodStartLogDate.toString(),
        periodEndLogDate = periodEndLogDate.toString()
    ).map { it.toDomain() }

    override suspend fun getRecentSummariesByType(
        summaryType: String,
        beforeLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<Summary> = summaryDao.findRecentBySummaryType(
        ownerId = ownerId,
        summaryType = summaryType,
        beforeLogDate = beforeLogDate.toString(),
        limit = limit
    ).map { it.toDomain() }

    override fun observeSummariesByType(
        summaryType: String,
        ownerId: String
    ): Flow<List<Summary>> = summaryDao.observeBySummaryType(
        ownerId = ownerId,
        summaryType = summaryType
    ).map { summaries ->
        summaries.map { it.toDomain() }
    }
}

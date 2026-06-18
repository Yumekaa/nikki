package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.SummarySection

interface SummarySectionRepository {
    suspend fun saveSummarySections(sections: List<SummarySection>)

    suspend fun getSectionsBySummaryId(summaryId: String): List<SummarySection>
}

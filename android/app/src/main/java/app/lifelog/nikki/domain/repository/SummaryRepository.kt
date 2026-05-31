package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.OwnerDefaults
import app.lifelog.nikki.domain.model.Summary
import java.time.LocalDate

interface SummaryRepository {
    suspend fun saveSummary(summary: Summary): Summary

    suspend fun getSummariesByPeriod(
        summaryType: String,
        periodStartLogDate: LocalDate,
        periodEndLogDate: LocalDate,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): List<Summary>
}

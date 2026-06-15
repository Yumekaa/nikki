package app.lifelog.nikki.domain.model

import java.time.LocalDate

data class ExistingTagCandidate(
    val name: String,
    val normalizedName: String,
    val usageCount: Int,
    val lastUsedLogDate: LocalDate?
)

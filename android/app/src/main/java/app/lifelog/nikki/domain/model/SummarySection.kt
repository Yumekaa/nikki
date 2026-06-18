package app.lifelog.nikki.domain.model

import java.time.Instant

data class SummarySection(
    val id: String,
    val ownerId: String = OwnerDefaults.LOCAL_OWNER_ID,
    val summaryId: String,
    val sectionType: String,
    val title: String,
    val body: String,
    val sourceMessageIds: List<String> = emptyList(),
    val rank: Int,
    val createdAt: Instant,
    val deletedAt: Instant? = null
)

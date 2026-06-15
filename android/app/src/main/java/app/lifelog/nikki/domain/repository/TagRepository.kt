package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.OwnerDefaults
import java.time.LocalDate

interface TagRepository {
    suspend fun saveGeneratedTags(
        tags: List<GeneratedTag>,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    )

    suspend fun getTagNamesByLogDate(
        logDate: LocalDate,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): List<String>

    suspend fun getExistingTagCandidates(
        startLogDate: LocalDate,
        endLogDate: LocalDate,
        limit: Int,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    ): List<ExistingTagCandidate>
}

package app.lifelog.nikki.domain.repository

import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.OwnerDefaults

interface TagRepository {
    suspend fun saveGeneratedTags(
        tags: List<GeneratedTag>,
        ownerId: String = OwnerDefaults.LOCAL_OWNER_ID
    )
}

package app.lifelog.nikki.data.repository

import app.lifelog.nikki.data.local.dao.MessageTagDao
import app.lifelog.nikki.data.local.dao.TagDao
import app.lifelog.nikki.data.local.entity.MessageTagEntity
import app.lifelog.nikki.data.local.entity.TagEntity
import app.lifelog.nikki.domain.model.ExistingTagCandidate
import app.lifelog.nikki.domain.model.GeneratedTag
import app.lifelog.nikki.domain.model.SyncStatus
import app.lifelog.nikki.domain.repository.TagRepository
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class RoomTagRepository(
    private val tagDao: TagDao,
    private val messageTagDao: MessageTagDao,
    private val idProvider: () -> String = { UUID.randomUUID().toString() },
    private val nowProvider: () -> Instant = { Instant.now() }
) : TagRepository {
    override suspend fun saveGeneratedTags(
        tags: List<GeneratedTag>,
        ownerId: String
    ) {
        tags.forEach { generatedTag ->
            val tag = getOrCreateTag(
                ownerId = ownerId,
                name = generatedTag.name.trim()
            )
            saveMessageTagLinks(
                tagId = tag.id,
                messageIds = generatedTag.messageIds
            )
        }
    }

    override suspend fun getTagNamesByLogDate(
        logDate: LocalDate,
        ownerId: String
    ): List<String> =
        tagDao.findByLogDate(
            ownerId = ownerId,
            logDate = logDate.toString()
        ).map { it.name }

    override suspend fun getExistingTagCandidates(
        startLogDate: LocalDate,
        endLogDate: LocalDate,
        limit: Int,
        ownerId: String
    ): List<ExistingTagCandidate> =
        tagDao.findExistingTagCandidates(
            ownerId = ownerId,
            startLogDate = startLogDate.toString(),
            endLogDate = endLogDate.toString(),
            limit = limit
        ).map { row ->
            ExistingTagCandidate(
                name = row.name,
                normalizedName = row.name.trim().removePrefix("#"),
                usageCount = row.usageCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                lastUsedLogDate = row.lastUsedLogDate?.let(LocalDate::parse)
            )
        }

    private suspend fun getOrCreateTag(
        ownerId: String,
        name: String
    ): TagEntity {
        val existingTag = tagDao.findByOwnerIdAndName(
            ownerId = ownerId,
            name = name
        )

        if (existingTag != null) {
            return existingTag
        }

        val now = nowProvider().toEpochMilli()
        val newTag = TagEntity(
            id = idProvider(),
            ownerId = ownerId,
            name = name,
            createdAtEpochMillis = now,
            updatedAtEpochMillis = now,
            deletedAtEpochMillis = null,
            syncStatus = SyncStatus.LOCAL_ONLY
        )

        tagDao.insertIgnore(newTag)

        return tagDao.findByOwnerIdAndName(
            ownerId = ownerId,
            name = name
        ) ?: newTag
    }

    private suspend fun saveMessageTagLinks(
        tagId: String,
        messageIds: List<String>
    ) {
        val now = nowProvider().toEpochMilli()
        messageIds.distinct().forEach { messageId ->
            messageTagDao.insertIgnore(
                MessageTagEntity(
                    messageId = messageId,
                    tagId = tagId,
                    createdAtEpochMillis = now,
                    deletedAtEpochMillis = null
                )
            )
        }
    }
}

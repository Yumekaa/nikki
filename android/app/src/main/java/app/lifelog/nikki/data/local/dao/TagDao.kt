package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.lifelog.nikki.data.local.entity.TagEntity

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tag: TagEntity): Long

    @Query(
        """
        SELECT * FROM tags
        WHERE ownerId = :ownerId
            AND name = :name
            AND deletedAtEpochMillis IS NULL
        LIMIT 1
        """
    )
    suspend fun findByOwnerIdAndName(ownerId: String, name: String): TagEntity?

    @Query(
        """
        SELECT tags.* FROM tags
        INNER JOIN message_tags ON message_tags.tagId = tags.id
        WHERE message_tags.messageId = :messageId
            AND tags.deletedAtEpochMillis IS NULL
            AND message_tags.deletedAtEpochMillis IS NULL
        ORDER BY tags.name ASC
        """
    )
    suspend fun findByMessageId(messageId: String): List<TagEntity>

    @Query(
        """
        SELECT DISTINCT tags.* FROM tags
        INNER JOIN message_tags ON message_tags.tagId = tags.id
        INNER JOIN messages ON messages.id = message_tags.messageId
        WHERE messages.ownerId = :ownerId
            AND messages.logDate = :logDate
            AND messages.deletedAtEpochMillis IS NULL
            AND tags.deletedAtEpochMillis IS NULL
            AND message_tags.deletedAtEpochMillis IS NULL
        ORDER BY tags.name ASC
        """
    )
    suspend fun findByLogDate(ownerId: String, logDate: String): List<TagEntity>

    @Query(
        """
        SELECT tags.name AS name,
            COUNT(*) AS usageCount,
            MAX(messages.logDate) AS lastUsedLogDate
        FROM tags
        INNER JOIN message_tags ON message_tags.tagId = tags.id
        INNER JOIN messages ON messages.id = message_tags.messageId
        WHERE messages.ownerId = :ownerId
            AND messages.logDate BETWEEN :startLogDate AND :endLogDate
            AND messages.deletedAtEpochMillis IS NULL
            AND tags.deletedAtEpochMillis IS NULL
            AND message_tags.deletedAtEpochMillis IS NULL
        GROUP BY tags.id, tags.name
        ORDER BY usageCount DESC, lastUsedLogDate DESC, tags.name ASC
        LIMIT :limit
        """
    )
    suspend fun findExistingTagCandidates(
        ownerId: String,
        startLogDate: String,
        endLogDate: String,
        limit: Int
    ): List<ExistingTagCandidateRow>
}

data class ExistingTagCandidateRow(
    val name: String,
    val usageCount: Long,
    val lastUsedLogDate: String?
)

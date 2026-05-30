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
}

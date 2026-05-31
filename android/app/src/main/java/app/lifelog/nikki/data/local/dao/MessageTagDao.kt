package app.lifelog.nikki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import app.lifelog.nikki.data.local.entity.MessageTagEntity

@Dao
interface MessageTagDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(messageTag: MessageTagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(messageTag: MessageTagEntity): Long
}

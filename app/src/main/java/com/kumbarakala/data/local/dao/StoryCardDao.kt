package com.kumbarakala.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kumbarakala.data.local.entity.StoryCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryCardDao {
    @Query("SELECT * FROM story_cards ORDER BY generatedDate DESC")
    fun getAllCards(): Flow<List<StoryCardEntity>>

    @Query("SELECT * FROM story_cards WHERE artisanId = :artisanId ORDER BY generatedDate DESC")
    fun getByArtisan(artisanId: Long): Flow<List<StoryCardEntity>>

    @Query("SELECT * FROM story_cards WHERE id = :id")
    suspend fun getById(id: Long): StoryCardEntity?

    @Query("SELECT * FROM story_cards WHERE category = :category ORDER BY generatedDate DESC")
    fun getByCategory(category: String): Flow<List<StoryCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(card: StoryCardEntity): Long

    @Update suspend fun update(card: StoryCardEntity)

    @Delete suspend fun delete(card: StoryCardEntity)

    @Query("SELECT COUNT(*) FROM story_cards WHERE artisanId = :artisanId")
    suspend fun getCountByArtisan(artisanId: Long): Int

    @Query("SELECT COUNT(*) FROM story_cards WHERE artisanId = :artisanId AND shared = 1")
    suspend fun getSharedCountByArtisan(artisanId: Long): Int

    @Query(
            "UPDATE story_cards SET shared = 1, shareCount = shareCount + 1, lastSharedAt = :timestamp WHERE id = :cardId"
    )
    suspend fun markShared(cardId: Long, timestamp: Long = System.currentTimeMillis()): Int
}

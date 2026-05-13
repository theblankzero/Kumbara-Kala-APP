package com.kumbarakala.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kumbarakala.data.local.entity.ArtisanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtisanDao {
    @Query("SELECT * FROM artisans WHERE id = :id")
    fun getArtisanById(id: Long): Flow<ArtisanEntity?>

    @Query("SELECT * FROM artisans WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): ArtisanEntity?

    @Query("SELECT * FROM artisans WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): ArtisanEntity?

    @Query("SELECT * FROM artisans ORDER BY yearsOfExperience DESC LIMIT :limit")
    fun getFeaturedArtisans(limit: Int = 10): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans ORDER BY RANDOM() LIMIT :limit")
    fun getRandomArtisans(limit: Int = 5): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans WHERE craftsmanshipStyle = :style ORDER BY yearsOfExperience DESC")
    fun getByStyle(style: String): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM artisans WHERE state = :state")
    fun getByState(state: String): Flow<List<ArtisanEntity>>

    @Query("SELECT COUNT(*) FROM artisans")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(artisan: ArtisanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(artisans: List<ArtisanEntity>)

    @Update suspend fun update(artisan: ArtisanEntity)

    @Query(
            "UPDATE artisans SET totalCardsGenerated = totalCardsGenerated + 1 WHERE id = :artisanId"
    )
    suspend fun incrementCardsGenerated(artisanId: Long): Int

    @Query("UPDATE artisans SET totalCardsShared = totalCardsShared + 1 WHERE id = :artisanId")
    suspend fun incrementCardsShared(artisanId: Long): Int
}

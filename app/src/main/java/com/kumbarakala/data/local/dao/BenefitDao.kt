package com.kumbarakala.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kumbarakala.data.local.entity.BenefitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BenefitDao {
    @Query("SELECT * FROM benefits WHERE category = :category")
    fun getBenefitsByCategory(category: String): Flow<List<BenefitEntity>>

    @Query("SELECT * FROM benefits") fun getAllBenefits(): Flow<List<BenefitEntity>>

    @Query("SELECT DISTINCT category FROM benefits") fun getAllCategories(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(benefits: List<BenefitEntity>)

    @Query("SELECT COUNT(*) FROM benefits") suspend fun getCount(): Int
}

package com.kumbarakala.data.repository

import com.kumbarakala.data.local.dao.BenefitDao
import com.kumbarakala.data.local.entity.BenefitEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BenefitRepository @Inject constructor(
    private val benefitDao: BenefitDao
) {
    fun getBenefitsByCategory(category: String): Flow<List<BenefitEntity>> =
        benefitDao.getBenefitsByCategory(category)

    fun getAllBenefits(): Flow<List<BenefitEntity>> = benefitDao.getAllBenefits()

    fun getAllCategories(): Flow<List<String>> = benefitDao.getAllCategories()

    suspend fun getCount(): Int = benefitDao.getCount()
}

package com.kumbarakala.data.repository

import com.kumbarakala.data.local.dao.ArtisanDao
import com.kumbarakala.data.local.entity.ArtisanEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtisanRepository @Inject constructor(
    private val artisanDao: ArtisanDao
) {
    fun getArtisan(id: Long): Flow<ArtisanEntity?> = artisanDao.getArtisanById(id)

    suspend fun login(email: String, password: String): ArtisanEntity? =
        artisanDao.login(email, password)

    suspend fun register(artisan: ArtisanEntity): Long =
        artisanDao.insert(artisan)

    suspend fun getByEmail(email: String): ArtisanEntity? =
        artisanDao.getByEmail(email)

    suspend fun updateProfile(artisan: ArtisanEntity) =
        artisanDao.update(artisan)

    fun getFeaturedArtisans(limit: Int = 10): Flow<List<ArtisanEntity>> =
        artisanDao.getFeaturedArtisans(limit)

    fun getRandomArtisans(limit: Int = 5): Flow<List<ArtisanEntity>> =
        artisanDao.getRandomArtisans(limit)

    fun getByStyle(style: String): Flow<List<ArtisanEntity>> =
        artisanDao.getByStyle(style)

    suspend fun getCount(): Int = artisanDao.getCount()

    suspend fun incrementCardsGenerated(artisanId: Long) =
        artisanDao.incrementCardsGenerated(artisanId)

    suspend fun incrementCardsShared(artisanId: Long) =
        artisanDao.incrementCardsShared(artisanId)
}

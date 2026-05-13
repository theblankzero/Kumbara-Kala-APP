package com.kumbarakala.data.repository

import com.kumbarakala.data.local.dao.StoryCardDao
import com.kumbarakala.data.local.entity.StoryCardEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoryCardRepository @Inject constructor(
    private val storyCardDao: StoryCardDao
) {
    fun getAllCards(): Flow<List<StoryCardEntity>> = storyCardDao.getAllCards()

    fun getByArtisan(artisanId: Long): Flow<List<StoryCardEntity>> =
        storyCardDao.getByArtisan(artisanId)

    fun getByCategory(category: String): Flow<List<StoryCardEntity>> =
        storyCardDao.getByCategory(category)

    suspend fun getById(id: Long): StoryCardEntity? = storyCardDao.getById(id)

    suspend fun insert(card: StoryCardEntity): Long = storyCardDao.insert(card)

    suspend fun update(card: StoryCardEntity) = storyCardDao.update(card)

    suspend fun delete(card: StoryCardEntity) = storyCardDao.delete(card)

    suspend fun getCountByArtisan(artisanId: Long): Int =
        storyCardDao.getCountByArtisan(artisanId)

    suspend fun getSharedCountByArtisan(artisanId: Long): Int =
        storyCardDao.getSharedCountByArtisan(artisanId)

    suspend fun markShared(cardId: Long) = storyCardDao.markShared(cardId)
}

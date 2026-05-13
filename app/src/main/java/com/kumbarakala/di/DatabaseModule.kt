package com.kumbarakala.di

import android.content.Context
import com.kumbarakala.data.local.KumbaraDatabase
import com.kumbarakala.data.local.dao.ArtisanDao
import com.kumbarakala.data.local.dao.BenefitDao
import com.kumbarakala.data.local.dao.ProductDao
import com.kumbarakala.data.local.dao.StoryCardDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KumbaraDatabase {
        return KumbaraDatabase.buildDatabase(context)
    }

    @Provides
    fun provideArtisanDao(database: KumbaraDatabase): ArtisanDao = database.artisanDao()

    @Provides
    fun provideProductDao(database: KumbaraDatabase): ProductDao = database.productDao()

    @Provides
    fun provideStoryCardDao(database: KumbaraDatabase): StoryCardDao = database.storyCardDao()

    @Provides
    fun provideBenefitDao(database: KumbaraDatabase): BenefitDao = database.benefitDao()
}

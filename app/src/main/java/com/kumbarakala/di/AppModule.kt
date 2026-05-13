package com.kumbarakala.di

import android.content.Context
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.data.remote.GeminiHealthService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.MediaType.Companion.toMediaType
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppPreferences(@ApplicationContext context: Context): AppPreferences {
        return AppPreferences(context)
    }

    @Provides
    @Singleton
    fun provideGeminiHealthService(): GeminiHealthService {
        return GeminiHealthService()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): okhttp3.OkHttpClient {
        val mockInterceptor = okhttp3.Interceptor { chain ->
            val uri = chain.request().url.toUri().toString()
            val responseString = if (uri.contains("products")) {
                """[
                    {"id":1, "title":"Mock Online Pot", "category":"Water Pots", "price":"₹200", "artisanName":"API Artisan", "village":"Cyber Village", "imageUrl":"https://picsum.photos/seed/mock/800/1000"}
                ]"""
            } else {
                "[]"
            }
            okhttp3.Response.Builder()
                .code(200)
                .message("OK")
                .request(chain.request())
                .protocol(okhttp3.Protocol.HTTP_1_0)
                .body(responseString.toByteArray().let {
                    okhttp3.ResponseBody.create("application/json".toMediaType(), it)
                })
                .addHeader("content-type", "application/json")
                .build()
        }
        return okhttp3.OkHttpClient.Builder()
            .addInterceptor(mockInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: okhttp3.OkHttpClient): retrofit2.Retrofit {
        return retrofit2.Retrofit.Builder()
            .baseUrl("https://indian.handicrafts.gov.in/")
            .client(okHttpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: retrofit2.Retrofit): com.kumbarakala.data.remote.api.ApiService {
        return retrofit.create(com.kumbarakala.data.remote.api.ApiService::class.java)
    }
}

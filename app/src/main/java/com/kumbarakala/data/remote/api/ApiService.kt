package com.kumbarakala.data.remote.api

import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.local.entity.ProductEntity
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("api/v1/artisans")
    suspend fun getArtisans(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): List<ArtisanEntity>

    @GET("api/v1/products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null
    ): List<ProductEntity>
}

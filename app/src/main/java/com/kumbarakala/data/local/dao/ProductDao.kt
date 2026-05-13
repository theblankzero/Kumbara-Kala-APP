package com.kumbarakala.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kumbarakala.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE category = :category ORDER BY createdAt DESC")
    fun getByCategory(category: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id") suspend fun getById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE artisanId = :artisanId ORDER BY createdAt DESC")
    fun getByArtisan(artisanId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isFeatured = 1 ORDER BY createdAt DESC LIMIT :limit")
    fun getFeaturedProducts(limit: Int = 10): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isTrending = 1 ORDER BY createdAt DESC LIMIT :limit")
    fun getTrendingProducts(limit: Int = 10): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR artisanName LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<ProductEntity>>

    @Query("SELECT DISTINCT category FROM products")
    fun getAllCategories(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update suspend fun update(product: ProductEntity)

    @Delete suspend fun delete(product: ProductEntity)

    @Query("SELECT COUNT(*) FROM products") suspend fun getCount(): Int

    // Non-suspend version used to force-open the database on app startup
    @Query("SELECT COUNT(*) FROM products") fun getCountSync(): Int

    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun getPagedProducts(): androidx.paging.PagingSource<Int, ProductEntity>

    @Query("SELECT * FROM products WHERE category = :category ORDER BY createdAt DESC")
    fun getPagedProductsByCategory(category: String): androidx.paging.PagingSource<Int, ProductEntity>

    @Query("SELECT * FROM products WHERE title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR artisanName LIKE '%' || :query || '%' OR village LIKE '%' || :query || '%'")
    fun searchPagedProducts(query: String): androidx.paging.PagingSource<Int, ProductEntity>
}

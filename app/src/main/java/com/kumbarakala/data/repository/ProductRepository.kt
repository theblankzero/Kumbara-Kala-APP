package com.kumbarakala.data.repository

import com.kumbarakala.data.local.dao.ProductDao
import com.kumbarakala.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao
) {
    fun getAllProducts(): Flow<List<ProductEntity>> = productDao.getAllProducts()

    fun getByCategory(category: String): Flow<List<ProductEntity>> =
        productDao.getByCategory(category)

    fun getByArtisan(artisanId: Long): Flow<List<ProductEntity>> =
        productDao.getByArtisan(artisanId)

    fun getFeaturedProducts(limit: Int = 10): Flow<List<ProductEntity>> =
        productDao.getFeaturedProducts(limit)

    fun getTrendingProducts(limit: Int = 10): Flow<List<ProductEntity>> =
        productDao.getTrendingProducts(limit)

    fun search(query: String): Flow<List<ProductEntity>> =
        productDao.search(query)

    fun getAllCategories(): Flow<List<String>> =
        productDao.getAllCategories()

    suspend fun getById(id: Long): ProductEntity? = productDao.getById(id)

    suspend fun insert(product: ProductEntity): Long = productDao.insert(product)

    suspend fun insertAll(products: List<ProductEntity>) = productDao.insertAll(products)

    suspend fun update(product: ProductEntity) = productDao.update(product)

    suspend fun delete(product: ProductEntity) = productDao.delete(product)

    suspend fun getCount(): Int = productDao.getCount()

    fun getPagedProducts(query: String = "", category: String = "All"): kotlinx.coroutines.flow.Flow<androidx.paging.PagingData<ProductEntity>> {
        return androidx.paging.Pager(
            config = androidx.paging.PagingConfig(pageSize = 20, enablePlaceholders = true),
            pagingSourceFactory = {
                if (query.isNotBlank()) {
                    productDao.searchPagedProducts(query)
                } else if (category != "All") {
                    productDao.getPagedProductsByCategory(category)
                } else {
                    productDao.getPagedProducts()
                }
            }
        ).flow
    }
}

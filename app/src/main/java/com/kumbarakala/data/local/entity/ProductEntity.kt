package com.kumbarakala.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imageUri: String = "",
    val imageUrl: String = "",
    val category: String,
    val title: String,
    val description: String = "",
    val artisanId: Long = 0,
    val artisanName: String = "",
    val village: String = "",
    val state: String = "",
    val price: String = "",
    val healthBenefits: String = "",
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

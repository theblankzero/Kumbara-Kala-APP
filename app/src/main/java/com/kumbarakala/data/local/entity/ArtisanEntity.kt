package com.kumbarakala.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "artisans")
data class ArtisanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val village: String,
    val state: String = "",
    val phone: String,
    val email: String,
    val password: String = "",
    val profileImagePath: String? = null,
    val bio: String = "",
    val heritageStory: String = "",
    val craftsmanshipStyle: String = "",
    val yearsOfExperience: Int = 0,
    val productImageUrl: String = "",
    val totalCardsGenerated: Int = 0,
    val totalCardsShared: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

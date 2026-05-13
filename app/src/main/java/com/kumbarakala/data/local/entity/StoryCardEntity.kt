package com.kumbarakala.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "story_cards")
data class StoryCardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imagePath: String,
    val generatedDate: Long = System.currentTimeMillis(),
    val artisanId: Long,
    val productId: Long = 0,
    val category: String = "",
    val title: String = "",
    val benefitsUsed: String = "",
    val shared: Boolean = false,
    val shareCount: Int = 0,
    val lastSharedAt: Long? = null
)

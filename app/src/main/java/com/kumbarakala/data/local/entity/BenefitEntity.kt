package com.kumbarakala.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "benefits")
data class BenefitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String,
    val benefitText: String,
    val benefitIcon: String = "leaf"
)

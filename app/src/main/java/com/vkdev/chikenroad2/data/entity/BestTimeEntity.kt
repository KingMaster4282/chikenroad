package com.vkdev.chikenroad2.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "best_times")
data class BestTimeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timeMillis: Long,
    val formatted: String,
    val createdAt: Long = System.currentTimeMillis()
)
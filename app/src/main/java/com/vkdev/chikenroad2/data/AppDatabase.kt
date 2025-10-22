package com.vkdev.chikenroad2.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vkdev.chikenroad2.data.dao.BestTimeDao
import com.vkdev.chikenroad2.data.entity.BestTimeEntity

@Database(entities = [BestTimeEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bestTimeDao(): BestTimeDao
}
package com.vkdev.chikenroad2.domain.repository

import com.vkdev.chikenroad2.data.entity.BestTimeEntity
import com.vkdev.chikenroad2.domain.model.BestTimeModel
import kotlinx.coroutines.flow.Flow

interface BestTimeRepository {
    suspend fun saveWinTime(ms: Long)
    fun getTop5(): Flow<List<BestTimeModel>>
}
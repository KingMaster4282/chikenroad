package com.vkdev.chikenroad2.data.repository

import com.vkdev.chikenroad2.data.dao.BestTimeDao
import com.vkdev.chikenroad2.data.entity.BestTimeEntity
import com.vkdev.chikenroad2.data.mappers.toDomain
import com.vkdev.chikenroad2.domain.model.BestTimeModel
import com.vkdev.chikenroad2.domain.repository.BestTimeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BaseTimeRepositoryImpl @Inject constructor(
    private val dao: BestTimeDao
): BestTimeRepository {
    override suspend fun saveWinTime(ms: Long) {
        val formatted = formatTime(ms)
        dao.insertTime(BestTimeEntity(timeMillis = ms, formatted = formatted))
    }

    override fun getTop5(): Flow<List<BestTimeModel>> =
        dao.getTop5Times().map { list -> list.map { it.toDomain() } }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}
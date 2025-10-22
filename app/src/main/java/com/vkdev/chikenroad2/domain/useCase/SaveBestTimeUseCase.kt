package com.vkdev.chikenroad2.domain.useCase

import com.vkdev.chikenroad2.domain.repository.BestTimeRepository
import javax.inject.Inject

class SaveBestTimeUseCase @Inject constructor(
    private val bestTimeRepository: BestTimeRepository
) {
    suspend fun invoke(ms: Long) {
        bestTimeRepository.saveWinTime(ms)
    }
}
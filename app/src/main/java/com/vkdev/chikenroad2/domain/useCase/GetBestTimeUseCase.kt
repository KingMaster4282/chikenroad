package com.vkdev.chikenroad2.domain.useCase

import com.vkdev.chikenroad2.domain.model.BestTimeModel
import com.vkdev.chikenroad2.domain.repository.BestTimeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBestTimeUseCase @Inject constructor(
    private val repository: BestTimeRepository
) {
    operator fun invoke(): Flow<List<BestTimeModel>> = repository.getTop5()
}
package com.vkdev.chikenroad2.data.mappers

import com.vkdev.chikenroad2.data.entity.BestTimeEntity
import com.vkdev.chikenroad2.domain.model.BestTimeModel


fun BestTimeEntity.toDomain(): BestTimeModel{
    return BestTimeModel(
        id = id,
        timeMillis = timeMillis,
        formatted = formatted
    )
}
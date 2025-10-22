package com.vkdev.chikenroad2.domain.repository

import com.vkdev.chikenroad2.domain.model.AppAudioSettings
import kotlinx.coroutines.flow.Flow

interface AudioSettingsRepository {
    fun observe(): Flow<AppAudioSettings>
    suspend fun setMusicEnabled(enabled: Boolean)
    suspend fun setSfxEnabled(enabled: Boolean)
}
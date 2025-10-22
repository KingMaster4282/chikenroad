package com.vkdev.chikenroad2.domain.useCase

import com.vkdev.chikenroad2.domain.repository.AudioSettingsRepository
import javax.inject.Inject

class SetMusicEnabledUseCase @Inject constructor(
    private val repo: AudioSettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repo.setMusicEnabled(enabled)
}
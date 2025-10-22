package com.vkdev.chikenroad2.domain.useCase

import com.vkdev.chikenroad2.domain.repository.AudioSettingsRepository
import javax.inject.Inject

class ObserveAudioSettingsUseCase @Inject constructor(
    private val repo: AudioSettingsRepository
) {
    operator fun invoke() = repo.observe()
}
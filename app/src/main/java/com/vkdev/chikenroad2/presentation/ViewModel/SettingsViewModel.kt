package com.vkdev.chikenroad2.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vkdev.chikenroad2.domain.model.AppAudioSettings
import com.vkdev.chikenroad2.domain.useCase.ObserveAudioSettingsUseCase
import com.vkdev.chikenroad2.domain.useCase.SetMusicEnabledUseCase
import com.vkdev.chikenroad2.domain.useCase.SetSfxEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observe: ObserveAudioSettingsUseCase,
    private val setMusic: SetMusicEnabledUseCase,
    private val setSfx: SetSfxEnabledUseCase,
) : ViewModel() {

    val uiState: StateFlow<AppAudioSettings> = observe()
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            AppAudioSettings()
        )

    fun onMusicToggled(enabled: Boolean) = viewModelScope.launch {
        setMusic(enabled)
    }

    fun onSfxToggled(enabled: Boolean) = viewModelScope.launch {
        setSfx(enabled)
    }
}
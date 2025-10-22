package com.vkdev.chikenroad2.data.repository

import android.content.Context
import com.vkdev.chikenroad2.domain.model.AppAudioSettings
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.vkdev.chikenroad2.domain.repository.AudioSettingsRepository
import kotlinx.coroutines.flow.map


private val Context.dataStore by preferencesDataStore("audio_prefs")

class AudioSettingsRepositoryImpl(private val context: Context) : AudioSettingsRepository {
    private val KEY_MUSIC = booleanPreferencesKey("music_enabled")
    private val KEY_SFX   = booleanPreferencesKey("sfx_enabled")

    override fun observe() = context.dataStore.data.map { p ->
        AppAudioSettings(
            musicEnabled = p[KEY_MUSIC] ?: true,
            sfxEnabled = p[KEY_SFX] ?: true
        )
    }

    override suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_MUSIC] = enabled }
    }

    override suspend fun setSfxEnabled(enabled: Boolean) {
        context.dataStore.edit {
            it[KEY_SFX] = enabled
        }
    }
}
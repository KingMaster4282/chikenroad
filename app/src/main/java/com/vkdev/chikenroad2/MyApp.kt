package com.vkdev.chikenroad2

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vkdev.chikenroad2.domain.repository.AudioSettingsRepository
import com.vkdev.chikenroad2.core.audio.AudioEngine
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MyApp : Application(), DefaultLifecycleObserver {

    @Inject
    lateinit var audio: AudioEngine
    @Inject lateinit var repo: AudioSettingsRepository


    override fun onCreate() {
        super<Application>.onCreate()

        CoroutineScope(Dispatchers.Default).launch {
            repo.observe().collect { settings ->
                audio.setMusicEnabled(settings.musicEnabled)
                audio.setSfxEnabled(settings.sfxEnabled)
            }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        audio.playBgm(R.raw.bgm_loop, looping = true)
        audio.resumeBgm()
    }

    override fun onStop(owner: LifecycleOwner) {
        audio.pauseBgm()
    }
}
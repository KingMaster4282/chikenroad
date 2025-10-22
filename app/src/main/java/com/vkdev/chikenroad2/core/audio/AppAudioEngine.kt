package com.vkdev.chikenroad2.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import javax.inject.Inject

class AppAudioEngine @Inject constructor(private val appContext: Context) : AudioEngine {

    private var musicEnabled = true
    private var sfxEnabled = true

    private var mediaPlayer: MediaPlayer? = null
    private val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(attrs)
        .build()
    private val sfxCache = mutableMapOf<Int, Int>()
    private val loaded = mutableSetOf<Int>()

    private val pending = mutableMapOf<Int, Int>()

    override fun playBgm(@RawRes resId: Int, looping: Boolean) {
        if (mediaPlayer?.isPlaying == true) return
        mediaPlayer = MediaPlayer.create(appContext, resId).apply {
            isLooping = looping
            setOnCompletionListener { /* no-op */ }
        }
    }

    override fun pauseBgm() {
        mediaPlayer?.takeIf { it.isPlaying }?.pause()
    }

    override fun resumeBgm() {
        if (musicEnabled) mediaPlayer?.start()
    }

    override fun stopBgm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    init {
        soundPool.setOnLoadCompleteListener { _, soundId, status ->
            if (status == 0) {
                loaded += soundId
                val count = pending.remove(soundId) ?: 0
                repeat(count) {
                    soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
                }
            }
        }
    }

    override fun playSfx(@RawRes resId: Int) {
        if (!sfxEnabled) return
        val soundId = sfxCache[resId] ?: run {
            val id = soundPool.load(appContext, resId, 1)
            sfxCache[resId] = id

            pending[id] = (pending[id] ?: 0) + 1
            return
        }

        if (soundId in loaded) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
        } else {
            pending[soundId] = (pending[soundId] ?: 0) + 1
        }
    }

    override fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (!enabled) pauseBgm() else resumeBgm()
    }

    override fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
    }
}
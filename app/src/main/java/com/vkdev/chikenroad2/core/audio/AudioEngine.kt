package com.vkdev.chikenroad2.core.audio

interface AudioEngine {
    fun playBgm(resId: Int, looping: Boolean = true)
    fun pauseBgm()
    fun resumeBgm()
    fun stopBgm()

    fun playSfx(resId: Int)
    fun setMusicEnabled(enabled: Boolean)
    fun setSfxEnabled(enabled: Boolean)
}
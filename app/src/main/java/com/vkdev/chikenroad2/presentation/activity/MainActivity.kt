package com.vkdev.chikenroad2.presentation.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.databinding.ActivityMainBinding
import com.vkdev.chikenroad2.core.audio.AudioEngine
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!
    @Inject
    lateinit var audio: AudioEngine
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rlPlay.setOnClickListener {
            playClickSfx()
            startActivity(Intent(this@MainActivity, GameActivity::class.java))
        }

        binding.rlRating.setOnClickListener {
            playClickSfx()
            startActivity(Intent(this@MainActivity, RatingActivity::class.java))
        }

        binding.rlSettings.setOnClickListener {
            playClickSfx()
            startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
        }
    }
    fun playClickSfx(){
        audio.playSfx(R.raw.click)
    }
}
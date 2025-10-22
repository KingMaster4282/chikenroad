package com.vkdev.chikenroad2.presentation.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.databinding.ActivitySettingsBinding
import com.vkdev.chikenroad2.core.audio.AudioEngine
import com.vkdev.chikenroad2.presentation.ViewModel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    private var _binding: ActivitySettingsBinding? = null
    private val binding get() = _binding!!
    @Inject
    lateinit var audio: AudioEngine
    private val vm: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.musicSwitch.setOnCheckedChangeListener { btn, checked ->
            if (!btn.isPressed) return@setOnCheckedChangeListener
            playClickSfx()
            vm.onMusicToggled(checked)
        }
        binding.sfxSwitch.setOnCheckedChangeListener { btn, checked ->
            if (!btn.isPressed) return@setOnCheckedChangeListener
            playClickSfx()
            vm.onSfxToggled(checked)
        }

        lifecycleScope.launchWhenStarted {
            vm.uiState.collect { settings ->
                binding.musicSwitch.setChecked(settings.musicEnabled,false)
                binding.sfxSwitch.setChecked(settings.sfxEnabled,false)
            }
        }

        binding.ivBack.setOnClickListener {
            playClickSfx()
            onBackPressedDispatcher.onBackPressed()
        }

        binding.rlTerms.setOnClickListener {
            playClickSfx()
            openWeb("https://www.iubenda.com/wp-content/uploads/2024/09/Sample-Terms-of-Use-Template_PDF-3.pdf")
        }

        binding.rlPrivacy.setOnClickListener {
            playClickSfx()
            openWeb("https://www.termsfeed.com/public/uploads/2021/12/sample-privacy-policy-template.pdf")
        }
    }

    fun openWeb(link: String){
        val urlIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(link)
        )
        startActivity(urlIntent)
    }

    fun playClickSfx(){
        audio.playSfx(R.raw.click)
    }
}
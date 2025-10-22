package com.vkdev.chikenroad2.presentation.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private var _binding: ActivityLoginBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dots = arrayOf(".", "..", "...")
        val duration = 5000L
        val interval = 500L
        val totalSteps = (duration / interval).toInt()

        var step = 0
        val handler = Handler(Looper.getMainLooper())

        val runnable = object : Runnable {
            override fun run() {
                val dotIndex = step % dots.size
                binding.tvText.text = "${getString(R.string.loading)}${dots[dotIndex]}"
                step++
                if (step < totalSteps) {
                    handler.postDelayed(this, interval)
                } else {
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                }
            }
        }

        handler.post(runnable)
    }
}
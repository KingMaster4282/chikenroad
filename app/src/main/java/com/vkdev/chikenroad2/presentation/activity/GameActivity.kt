package com.vkdev.chikenroad2.presentation.activity

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.lifecycleScope
import com.vkdev.chikenroad2.databinding.ActivityGameBinding
import com.vkdev.chikenroad2.presentation.ViewModel.GameViewModel
import com.vkdev.chikenroad2.presentation.dialog.GameOverDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.getValue
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.core.animation.flipToImage
import com.vkdev.chikenroad2.core.animation.playGatherScatter
import com.vkdev.chikenroad2.core.audio.AudioEngine
import com.vkdev.chikenroad2.presentation.dialog.CustomDialogFragment
import javax.inject.Inject

@AndroidEntryPoint
class GameActivity : AppCompatActivity(), CustomDialogFragment.OnResultDialogActionListener {

    private var _binding: ActivityGameBinding? = null
    private val binding get() = _binding!!

    private val vm: GameViewModel by viewModels()
    private val TOTAL_MS = 20_000L

    private lateinit var animator: ValueAnimator
    @Inject
    lateinit var audio: AudioEngine
    private var animatorStarted = false

    private val imageViews by lazy {
        listOf(
            binding.iv1,
            binding.iv2,
            binding.iv3,
            binding.iv4,
            binding.iv5,
            binding.iv6,
            binding.iv7,
            binding.iv8,
            binding.iv9,
            binding.iv10,
            binding.iv11,
            binding.iv12,
        )
    }

    private val frames by lazy {
        listOf(
            binding.fl1,
            binding.fl2,
            binding.fl3,
            binding.fl4,
            binding.fl5,
            binding.fl6,
            binding.fl7,
            binding.fl8,
            binding.fl9,
            binding.fl10,
            binding.fl11,
            binding.fl12,
        )
    }

    private var lastShownRes: IntArray = IntArray(12) { 0 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initAnimatorIfNeeded()

        frames.forEachIndexed { index, iv ->
            iv.setOnClickListener {
                playClickSfx()
                vm.onCardClicked(index)
            }
        }

        binding.gameProgress.max = 100
        binding.gameProgress.progress = 100

        binding.btnSettings.setOnClickListener {
            playClickSfx()
            vm.togglePause()
            startActivity(Intent(this@GameActivity, SettingsActivity::class.java))
        }

        binding.btnHome.setOnClickListener {
            playClickSfx()
            finish()
        }

        lifecycleScope.launch {
            vm.ui.collectLatest { state ->
                if (state.isRunning && !animatorStarted) {
                    if (!::animator.isInitialized) initAnimatorIfNeeded()
                    animator.cancel()
                    animatorStarted = true
                    animator.start()
                }
                val playTime = (TOTAL_MS - state.remainingMillis)
                    .coerceIn(0L, TOTAL_MS)
                animator.currentPlayTime = playTime

                if (state.gameWon) {
                    animator.pause()
                    animatorStarted = false
                } else if (state.gameOver) {
                    animator.pause()
                    animator.currentPlayTime = TOTAL_MS
                    animatorStarted = false
                }

                if (!state.isRunning && !state.gameWon && !state.gameOver) {
                    animator.pause()
                    animatorStarted = false
                }

                if (state.isPaused && animator.isRunning) {
                    animator.pause()
                } else if (!state.isPaused && state.isRunning && !state.gameOver && !state.gameWon) {
                    if (animator.isPaused) animator.resume()
                }

                state.cards.forEachIndexed { i, card ->
                    val newRes = if (card.isRevealed || card.isMatched) card.imageRes else R.drawable.ic_question
                    val prev = lastShownRes[i]
                    if (prev == 0) {
                        imageViews[i].setImageResource(newRes)
                    } else if (prev != newRes) {
                        frames[i].flipToImage(imageViews[i], newRes, 240L)
                    }
                    if(state.isRunning){
                        lastShownRes[i] = newRes
                    }

                    frames[i].isEnabled = state.isRunning && !state.isPaused && !state.isInputLocked && !card.isMatched
                }

                when {
                    state.gameWon -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            updateEffect(25f)
                        }
                            CustomDialogFragment()
                                .show(supportFragmentManager, "CustomDialogFragment")
                        vm.dialogShowed()
                    }

                    state.gameOver -> {
                        GameOverDialog()
                            .show(supportFragmentManager, "GameOverDialog")
                    }
                }
            }
        }

        vm.previewBoard()

        binding.rlPlay.setOnClickListener {
            playClickSfx()
            binding.rlPlay.visibility = View.INVISIBLE
            binding.tvHint.visibility = View.INVISIBLE
            binding.rlHint.visibility = View.INVISIBLE
            vm.startGame()
            binding.gridLayout.playGatherScatter()
        }
    }

    private var animatorReady = false

    private fun initAnimatorIfNeeded() {
        if (animatorReady) return
        animator = ValueAnimator.ofInt(100, 0).apply {
            duration = TOTAL_MS
            interpolator = LinearInterpolator()
            addUpdateListener { a ->
                binding.gameProgress.progress = a.animatedValue as Int
            }
        }
        animatorReady = true
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun updateEffect(progress: Float) {
        if (progress > 0) {
            val blur = RenderEffect.createBlurEffect(
                progress, progress, Shader.TileMode.CLAMP
            )
            binding.main.setRenderEffect(blur)
        } else {
            binding.main.setRenderEffect(null)
        }
    }

    override fun onResume() {
        super.onResume()
        vm.resume()

        initAnimatorIfNeeded()
        val s = vm.ui.value
        val playTime = (TOTAL_MS - s.remainingMillis).coerceIn(0L, TOTAL_MS)
        animator.currentPlayTime = playTime
        if (!s.isPaused && s.isRunning && !s.gameOver && !s.gameWon && animator.isPaused) {
            animator.resume()
        }
    }

    override fun onStop() {
        super.onStop()
        vm.pauseGame()
        if (animatorReady && animator.isRunning) animator.pause()
    }

    fun resetGame(){
        binding.rlPlay.visibility = View.VISIBLE
        binding.tvHint.visibility = View.VISIBLE
        binding.rlHint.visibility = View.VISIBLE
        lastShownRes = IntArray(12) { 0 }
        vm.previewBoard()
    }

    fun playClickSfx(){
        audio.playSfx(R.raw.click)
    }

    override fun onResumeClicked() {
        finish()
    }

    override fun onRestartClicked() {
        resetGame()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            updateEffect(0f)
        }
    }

    override fun onExitClicked() {
        startActivity(Intent(this@GameActivity, RatingActivity::class.java))
    }
}
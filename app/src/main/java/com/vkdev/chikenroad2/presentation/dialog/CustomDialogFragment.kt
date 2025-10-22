package com.vkdev.chikenroad2.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import androidx.appcompat.app.AppCompatDialog
import androidx.fragment.app.DialogFragment
import com.vkdev.chikenroad2.databinding.DialogCustomBinding
import com.vkdev.chikenroad2.presentation.ViewModel.GameViewModel
import kotlin.getValue
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.core.audio.AudioEngine
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CustomDialogFragment : DialogFragment() {

    private val viewModel: GameViewModel by activityViewModels()
    @Inject
    lateinit var audio: AudioEngine
    interface OnResultDialogActionListener {
        fun onResumeClicked()
        fun onRestartClicked()
        fun onExitClicked()
    }

    private var actionListener: OnResultDialogActionListener? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        actionListener = parentFragment as? OnResultDialogActionListener
            ?: activity as? OnResultDialogActionListener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = AppCompatDialog(requireContext())

        dialog.supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val binding = DialogCustomBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)

        lifecycleScope.launch {
            viewModel.ui.flowWithLifecycle(lifecycle)
                .collectLatest { s ->
                    if (s.timeSpentMillis != null) {
                        binding.tvTime.text = "${getString(R.string.yourTime)} ${formatTime(s.timeSpentMillis)}"
                    }
                }
        }

        binding.rlNext.setOnClickListener {
            playClickSfx()
            actionListener?.onExitClicked()
        }

        binding.ivAgain.setOnClickListener {
            playClickSfx()
            actionListener?.onRestartClicked()
            dismiss()
        }

        binding.ivHome.setOnClickListener {
            playClickSfx()
            dismiss()
            actionListener?.onResumeClicked()
        }



        return dialog
    }
    fun playClickSfx(){
        audio.playSfx(R.raw.click)
    }
    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
    }
}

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
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.databinding.DialogGameOverBinding
import com.vkdev.chikenroad2.core.audio.AudioEngine
import com.vkdev.chikenroad2.presentation.dialog.CustomDialogFragment.OnResultDialogActionListener
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class GameOverDialog : DialogFragment() {
    private var actionListener: OnResultDialogActionListener? = null
    @Inject
    lateinit var audio: AudioEngine

    override fun onAttach(context: Context) {
        super.onAttach(context)
        actionListener = parentFragment as? OnResultDialogActionListener
            ?: activity as? OnResultDialogActionListener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = AppCompatDialog(requireContext())

        dialog.supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val binding = DialogGameOverBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.setCanceledOnTouchOutside(false)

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

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
    }
    fun playClickSfx(){
        audio.playSfx(R.raw.click)
    }
}
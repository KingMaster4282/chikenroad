package com.vkdev.chikenroad2.presentation.element

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.content.withStyledAttributes
import com.vkdev.chikenroad2.R

class OwnSwitch @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    fun interface OnCheckedChangeListener {
        fun onCheckedChanged(button: OwnSwitch, isChecked: Boolean)
    }

    private val track = ImageView(context).apply {
        scaleType = ImageView.ScaleType.FIT_XY
        isClickable = false
    }
    private val thumb = ImageView(context).apply {
        isClickable = false
        elevation = 2f
    }

    var isChecked: Boolean = false
        private set

    private val STATE_CHECKED = intArrayOf(android.R.attr.state_checked)
    private val STATE_UNCHECKED = intArrayOf(-android.R.attr.state_checked)

    private fun applyDrawableState() {
        val state = if (isChecked) STATE_CHECKED else STATE_UNCHECKED
        thumb.setImageState(state, true)
        track.setImageState(state, true)
    }

    private var thumbMarginH = dp(9)
    private var thumbMarginV = dp(0)

    private var listener: OnCheckedChangeListener? = null

    fun setOnCheckedChangeListener(listener: OnCheckedChangeListener?) {
        this.listener = listener
    }
    fun setChecked(checked: Boolean, animate: Boolean = true) {
        if (isChecked == checked) return
        isChecked = checked
        applyDrawableState()
        moveThumb(if (checked) 1f else 0f, animate)
        listener?.onCheckedChanged(this, isChecked)
    }

    fun toggle() = setChecked(!isChecked, true)

    init {
        isClickable = true


        addView(track, LayoutParams(MATCH_PARENT, MATCH_PARENT))
        addView(thumb, LayoutParams(dp(29), dp(25)))

        context.withStyledAttributes(attrs, R.styleable.MiniImageSwitch) {
            getResourceId(R.styleable.MiniImageSwitch_mis_trackSrc, 0).takeIf { it != 0 }?.let {
                track.setImageResource(it)
            }
            getResourceId(R.styleable.MiniImageSwitch_mis_thumbSrc, 0).takeIf { it != 0 }?.let {
                thumb.setImageResource(it)
            }
            isChecked = getBoolean(R.styleable.MiniImageSwitch_mis_checked, false)
            applyDrawableState()
        }

        setOnClickListener { toggle() }
        post { moveThumb(if (isChecked) 1f else 0f, animate = false) }
    }

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val defW = dp(64)
        val defH = dp(36)
        val w = resolveSize(defW, wSpec)
        val h = resolveSize(defH, hSpec)

        measureChild(
            track,
            MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
        )

        val availH = (h - 2 * thumbMarginV).coerceAtLeast(1)
        val availW = (w - 2 * thumbMarginH).coerceAtLeast(1)
        measureChild(
            thumb,
            MeasureSpec.makeMeasureSpec(availW, MeasureSpec.AT_MOST),
            MeasureSpec.makeMeasureSpec(availH, MeasureSpec.AT_MOST) // ← ключова відмінність
        )

        setMeasuredDimension(w, h)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        track.layout(0, 0, width, height)

        val thW = thumb.measuredWidth
        val thH = thumb.measuredHeight
        val left = thumbMarginH
        val top  = thumbMarginV
        thumb.layout(left, top, left + thW, top + thH)

        moveThumb(if (isChecked) 1f else 0f, animate = false)
    }


    private fun moveThumb(fractionRight: Float, animate: Boolean) {
        if (width == 0 || thumb.width == 0) return
        val leftBound = thumbMarginH
        val rightBound = width - thumbMarginH - thumb.width
        val targetX = leftBound + (rightBound - leftBound) * fractionRight
        val tx = targetX.toFloat() - thumb.left
        if (animate) thumb.animate().translationX(tx).setDuration(140).start()
        else thumb.translationX = tx
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
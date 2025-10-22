package com.vkdev.chikenroad2.presentation.element

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import androidx.annotation.ColorInt
import androidx.appcompat.widget.AppCompatTextView
import com.vkdev.chikenroad2.R

class OwnTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : AppCompatTextView(context, attrs, defStyle) {

    enum class FillMode { SOLID, GRADIENT }
    enum class Orientation { VERTICAL, HORIZONTAL, DIAGONAL }

    var shadowEnabled: Boolean = false
        set(value) { field = value; invalidate() }

    @get:ColorInt
    @get:JvmName("getShadowColorCompat")
    @set:JvmName("setShadowColorCompat")
    var shadowColor: Int = Color.argb(64, 0, 0, 0)
        set(value) { field = value; invalidate() }

    @get:JvmName("getShadowRadiusPx")
    @set:JvmName("setShadowRadiusPx")
    var shadowRadiusPx: Float = 4f
        set(value) { field = value; invalidate() }

    @get:JvmName("getShadowDxPx")
    @set:JvmName("setShadowDxPx")
    var shadowDx: Float = 0f
        set(value) { field = value; invalidate() }

    @get:JvmName("getShadowDyPx")
    @set:JvmName("setShadowDyPx")
    var shadowDy: Float = 4f
        set(value) { field = value; invalidate() }

    @ColorInt
    var strokeColor: Int = Color.WHITE
        set(value) { field = value; invalidate() }

    var strokeWidthPx: Float = 2f
        set(value) {
            field = value
            invalidate()
        }

    var fillMode: FillMode = FillMode.GRADIENT
        set(value) { field = value; invalidate() }

    @ColorInt var textSolidColor: Int = currentTextColor
        set(value) { field = value; if (fillMode == FillMode.SOLID) invalidate() }

    @ColorInt var gradientStartColor: Int = Color.parseColor("#FFBB00")
        set(value) { field = value; rebuildShaderAndInvalidate() }

    @ColorInt var gradientCenterColor: Int? = null
        set(value) { field = value; rebuildShaderAndInvalidate() }

    @ColorInt var gradientEndColor: Int = Color.parseColor("#C86B00")
        set(value) { field = value; rebuildShaderAndInvalidate() }
    @set:JvmName("setGradientOrientationCompat")
    var gradientOrientation: Orientation = Orientation.VERTICAL
        set(value) { field = value; rebuildShaderAndInvalidate() }

    private var gradient: LinearGradient? = null

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        if (attrs != null) {
            val a = context.obtainStyledAttributes(attrs, R.styleable.GradientStrokeTextView)
            strokeColor = a.getColor(R.styleable.GradientStrokeTextView_strokeColor, strokeColor)
            strokeWidthPx = a.getDimension(R.styleable.GradientStrokeTextView_strokeWidth, strokeWidthPx)

            val useGrad = a.getBoolean(R.styleable.GradientStrokeTextView_useGradient, true)
            fillMode = if (useGrad) FillMode.GRADIENT else FillMode.SOLID

            textSolidColor = a.getColor(
                R.styleable.GradientStrokeTextView_textSolidColor,
                currentTextColor
            )

            if (a.hasValue(R.styleable.GradientStrokeTextView_gradientStartColor)) {
                gradientStartColor = a.getColor(
                    R.styleable.GradientStrokeTextView_gradientStartColor,
                    gradientStartColor
                )
            }
            if (a.hasValue(R.styleable.GradientStrokeTextView_gradientCenterColor)) {
                gradientCenterColor = a.getColor(
                    R.styleable.GradientStrokeTextView_gradientCenterColor,
                    Color.TRANSPARENT
                )
            }
            if (a.hasValue(R.styleable.GradientStrokeTextView_gradientEndColor)) {
                gradientEndColor = a.getColor(
                    R.styleable.GradientStrokeTextView_gradientEndColor,
                    gradientEndColor
                )
            }

            val oriOrdinal = a.getInt(
                R.styleable.GradientStrokeTextView_gradientOrientation,
                Orientation.VERTICAL.ordinal
            )
            gradientOrientation = Orientation.values()[oriOrdinal]
            shadowEnabled = a.getBoolean(R.styleable.GradientStrokeTextView_shadowEnabled, shadowEnabled)
            if (a.hasValue(R.styleable.GradientStrokeTextView_shadowColor)) {
                shadowColor = a.getColor(R.styleable.GradientStrokeTextView_shadowColor, shadowColor)
            }
            shadowRadiusPx = a.getDimension(R.styleable.GradientStrokeTextView_shadowRadius, shadowRadiusPx)
            shadowDx = a.getDimension(R.styleable.GradientStrokeTextView_shadowDx, shadowDx)
            shadowDy = a.getDimension(R.styleable.GradientStrokeTextView_shadowDy, shadowDy)

            a.recycle()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildShader(w, h)
    }

    private fun rebuildShaderAndInvalidate() {
        if (width > 0 && height > 0) {
            buildShader(width, height)
        } else {
            gradient = null
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        val extra = kotlin.math.ceil(strokeWidthPx).toInt()

        val wMode = MeasureSpec.getMode(widthMeasureSpec)
        val hMode = MeasureSpec.getMode(heightMeasureSpec)

        var w = measuredWidth
        var h = measuredHeight

        if (wMode != MeasureSpec.EXACTLY) w += extra * 2
        if (hMode != MeasureSpec.EXACTLY) h += extra * 2

        setMeasuredDimension(w, h)
    }

    private fun buildShader(w: Int, h: Int) {
        if (w <= 0 || h <= 0) { gradient = null; return }

        val colors = if (gradientCenterColor != null) {
            intArrayOf(gradientStartColor, gradientCenterColor!!, gradientEndColor)
        } else {
            intArrayOf(gradientStartColor, gradientEndColor)
        }

        val (x0, y0, x1, y1) = when (gradientOrientation) {
            Orientation.VERTICAL   -> floatArrayOf(0f, 0f, 0f, h.toFloat())
            Orientation.HORIZONTAL -> floatArrayOf(0f, 0f, w.toFloat(), 0f)
            Orientation.DIAGONAL   -> floatArrayOf(0f, 0f, w.toFloat(), h.toFloat())
        }

        gradient = LinearGradient(
            x0, y0, x1, y1,
            colors, null, Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        val p = paint
        val oldShader = p.shader
        val oldStyle = p.style
        val oldStroke = p.strokeWidth
        val oldJoin = p.strokeJoin
        val oldColor = currentTextColor

        p.clearShadowLayer()
        setTextColor(strokeColor)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = strokeWidthPx
        p.strokeJoin = Paint.Join.ROUND
        super.onDraw(canvas)

        if (shadowEnabled) {
            p.setShadowLayer(shadowRadiusPx, shadowDx, shadowDy, shadowColor)
        } else {
            p.clearShadowLayer()
        }

        p.style = Paint.Style.FILL
        when (fillMode) {
            FillMode.GRADIENT -> {
                p.shader = gradient
                setTextColor(oldColor)
            }
            FillMode.SOLID -> {
                p.shader = null
                setTextColor(textSolidColor)
            }
        }
        super.onDraw(canvas)

        p.clearShadowLayer()
        p.shader = oldShader
        p.style = oldStyle
        p.strokeWidth = oldStroke
        p.strokeJoin = oldJoin
        setTextColor(oldColor)
    }

    fun setGradientColors(@ColorInt start: Int, @ColorInt end: Int, @ColorInt center: Int? = null) {
        gradientStartColor = start
        gradientEndColor = end
        gradientCenterColor = center
    }

    fun setSolidTextColor(@ColorInt color: Int) { textSolidColor = color }

    fun setUseGradient(use: Boolean) { fillMode = if (use) FillMode.GRADIENT else FillMode.SOLID }

    fun setGradientOrientation(orientation: Orientation) { gradientOrientation = orientation }
}

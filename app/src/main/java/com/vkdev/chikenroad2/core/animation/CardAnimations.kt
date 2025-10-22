package com.vkdev.chikenroad2.core.animation

import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.view.doOnPreDraw
import com.vkdev.chikenroad2.R

fun FrameLayout.flipToImage(
    image: ImageView,
    @DrawableRes newRes: Int,
    duration: Long = 240L
) {
    ensureFlipCameraDistance()
    if (getTag(R.id.tag_flip_animating) == true) return
    setTag(R.id.tag_flip_animating, true)

    setLayerType(View.LAYER_TYPE_HARDWARE, null)
    animate().rotationY(90f)
        .setDuration(duration / 2)
        .setInterpolator(AccelerateDecelerateInterpolator())
        .withEndAction {
            image.setImageResource(newRes)
            rotationY = -90f
            animate().rotationY(0f)
                .setDuration(duration / 2)
                .setInterpolator(OvershootInterpolator(1.05f))
                .withEndAction {
                    setLayerType(View.LAYER_TYPE_NONE, null)
                    setTag(R.id.tag_flip_animating, false)
                }
                .start()
        }
        .start()
}

fun FrameLayout.ensureFlipCameraDistance() {
    if (getTag(R.id.tag_camera_distance_set) == true) return
    val scale = resources.displayMetrics.density
    cameraDistance = 8000f * scale
    setTag(R.id.tag_camera_distance_set, true)
}

fun GridLayout.playGatherScatter(
    gatherDuration: Long = 220L,
    scatterDuration: Long = 420L,
    stagger: Long = 30L
) {
    if (width == 0 || height == 0) {
        doOnPreDraw { playGatherScatter(gatherDuration, scatterDuration, stagger) }
        return
    }

    val centerX = width / 2f
    val centerY = height / 2f

    forEachChildIndexed { index, child ->
        val childCenterX = child.x + child.width / 2f
        val childCenterY = child.y + child.height / 2f

        val dxToCenter = centerX - childCenterX
        val dyToCenter = centerY - childCenterY

        child.animate().cancel()
        child.animate()
            .translationXBy(dxToCenter)
            .translationYBy(dyToCenter)
            .setStartDelay(index * stagger)
            .setDuration(gatherDuration)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                child.animate()
                    .translationXBy(-dxToCenter)
                    .translationYBy(-dyToCenter)
                    .setStartDelay(0)
                    .setDuration(scatterDuration)
                    .setInterpolator(OvershootInterpolator(1.2f))
                    .start()
            }
            .start()
    }
}

private inline fun GridLayout.forEachChildIndexed(block: (index: Int, child: View) -> Unit) {
    val count = childCount
    for (i in 0 until count) {
        val v = getChildAt(i)
        if (v is ViewGroup || v is View) block(i, v)
    }
}
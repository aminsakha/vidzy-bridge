package ir.kidzyland.story.view.utils.extension

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.HorizontalScrollView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderEffectBlur
import eightbitlab.com.blurview.RenderEffectPrecision
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzyland.story.util.MusicManager

fun View.show() {
    try {
        this.visibility = View.VISIBLE
    } catch (e: Exception) {
    }
}

fun View.hide() {
    try {
        this.visibility = View.INVISIBLE
    } catch (e: Exception) {
    }
}

fun View.gone() {
    try {
        this.visibility = View.GONE
    } catch (e: Exception) {
    }
}

fun View.visibleOrInvisible(isVisible: Boolean) {
    try {
        this.visibility = if (isVisible) View.VISIBLE else View.INVISIBLE
    } catch (e: Exception) {
    }
}
fun View.visibleOrGone(isVisible: Boolean) {
    try {
        this.visibility = if (isVisible) View.VISIBLE else View.GONE
    } catch (e: Exception) {
    }
}

fun View.isVisible(): Boolean = this.visibility == View.VISIBLE

fun View.fade() {
    alpha = 0f
}

fun View.unFade() {
    alpha = 1f
}

fun View.isFade(): Boolean = alpha == 0f

fun View.changeFadeState(show: Boolean) {
    if (show) {
        unFade()
    } else {
        fade()
    }
}

fun View.dpToPx(dip: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dip.toFloat(), resources.displayMetrics)
        .toInt()

/**
 * Change background color of a shape set as view's background
 */
fun View.changeDrawableBackgroundColor(
    @ColorInt backgroundColor: Int,
    strokeWidthDp: Int = 0,
    @ColorInt strokeColor: Int = 0
) {
    try {
        val bgShape = background as GradientDrawable
        bgShape.setColor(backgroundColor)
        if (strokeWidthDp > 0)
            bgShape.setStroke(this.dpToPx(strokeWidthDp), strokeColor)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun TextView.changeTextColor(@ColorRes color: Int) {
    setTextColor(ContextCompat.getColor(context, color))
}

/**
 * Custom click listener
 **/

fun View.setStoryClickListener(onClick: () -> Unit) {
    setOnClickListener {
        try {
            MusicManager.getInstance().playClickSound(context)
            val scaleDown = AnimatorSet()
            scaleDown.playTogether(
                ObjectAnimator.ofFloat(this, "scaleX", 1f, 0.7f, 1f),
                ObjectAnimator.ofFloat(this, "scaleY", 1f, 0.7f, 1f)
            )
            scaleDown.duration = 200
            scaleDown.interpolator = AccelerateDecelerateInterpolator()
            scaleDown.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    try {
                        onClick()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            })
            scaleDown.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

fun HorizontalScrollView.scrollToRight() {
    val lastChild = getChildAt(childCount - 1)
    val right = lastChild.right + paddingRight
    val animator = ObjectAnimator.ofInt(this, "scrollX", right)
    animator.duration = 10000
    animator.startDelay = 1000
    animator.start()
}

@BindingAdapter("selectable")
fun TextView.bindSelectable(selectable: Boolean) {
    isSelected = selectable
}

/**
 * BlurView
 */

fun BlurView.applyBlur(
    context: Context,
    rootView: ViewGroup,
    radius: Float = 20f,
    autoUpdate: Boolean = true,
    precision: RenderEffectPrecision = RenderEffectPrecision.DOWNSCALED
) {
    outlineProvider = ViewOutlineProvider.BACKGROUND
    clipToOutline = true

    val blurAlgorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        RenderEffectBlur(this, precision)
    } else {
        @Suppress("DEPRECATION")
        RenderScriptBlur(context)
    }

    setupWith(rootView)
        .setBlurAlgorithm(blurAlgorithm)
        .setBlurRadius(radius)
        .setBlurAutoUpdate(autoUpdate)
}
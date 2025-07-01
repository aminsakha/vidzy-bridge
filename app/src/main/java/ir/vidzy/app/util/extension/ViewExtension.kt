package ir.vidzy.app.util.extension

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.RequiresApi
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.ui.StyledPlayerView
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.util.MusicManager

fun View.show() {
    try {
        this.visibility = View.VISIBLE
    } catch (e: Exception) {
        Logger.e(e)
    }
}

fun View.hide() {
    try {
        this.visibility = View.INVISIBLE
    } catch (e: Exception) {
        Logger.e(e)
    }
}

fun View.gone() {
    try {
        this.visibility = View.GONE
    } catch (e: Exception) {
        Logger.e(e)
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
        Logger.e(e)
    }
}

fun TextView.changeTextColor(@ColorRes color: Int) {
    setTextColor(ContextCompat.getColor(context, color))
}

fun View.setTvFocusableChange() {
    this.isFocusable = true
    this.setOnFocusChangeListener { view, hasFocus ->
        if (hasFocus) {
            scaleX = 1.08F
            scaleY = 1.08F
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                foreground = view.context.getDrawable(R.color.secondary_transparent_50)
            }
        } else {
            scaleX = 1.0F
            scaleY = 1.0F
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                foreground = view.context.getDrawable(R.color.transparent)
            }
        }

    }
}

/**
 * Custom click listener
 **/

fun View.setVidzyClickListener(onClick: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        setTvFocusableChange()
    }
    setOnClickListener {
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
                onClick()
            }
        })
        scaleDown.start()
    }
}

fun View.setMargins(
    leftMarginPx: Int? = null,
    topMarginPx: Int? = null,
    rightMarginPx: Int? = null,
    bottomMarginPx: Int? = null
) {
    if (layoutParams is ViewGroup.MarginLayoutParams) {
        val params = layoutParams as ViewGroup.MarginLayoutParams
        leftMarginPx?.run { params.leftMargin = leftMarginPx }
        topMarginPx?.run { params.topMargin = topMarginPx }
        rightMarginPx?.run { params.rightMargin = rightMarginPx }
        bottomMarginPx?.run { params.bottomMargin = bottomMarginPx }
        requestLayout()
    }
}


infix fun View.startToStartOf(target: View) {
    ConstraintSet().apply {
        clone(parent as ConstraintLayout)
        connect(id, ConstraintSet.START, target.id, ConstraintSet.START)
        applyTo(parent as ConstraintLayout)
    }
}

infix fun View.endToEndOf(target: View) {
    ConstraintSet().apply {
        clone(parent as ConstraintLayout)
        connect(id, ConstraintSet.END, target.id, ConstraintSet.END)
        applyTo(parent as ConstraintLayout)
    }
}

infix fun View.topToBottomOf(target: View) {
    ConstraintSet().apply {
        clone(parent as ConstraintLayout)
        connect(id, ConstraintSet.TOP, target.id, ConstraintSet.BOTTOM)
        applyTo(parent as ConstraintLayout)
    }
}


@BindingAdapter("selectable")
fun TextView.bindSelectable(selectable: Boolean) {
    isSelected = selectable
}
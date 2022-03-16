package ir.kidzyland.story.view.utils.extension

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.HorizontalScrollView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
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
        MusicManager.getInstance().playClickSound(context)
        val scaleDown = AnimatorSet()
        scaleDown.playTogether(
            ObjectAnimator.ofFloat(this, "scaleX", 1f, 0.7f, 1f),
            ObjectAnimator.ofFloat(this, "scaleY", 1f, 0.7f, 1f)
        )
        scaleDown.duration = 200
        scaleDown.interpolator = AccelerateDecelerateInterpolator()
        scaleDown.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator?) {
                onClick()
            }
        })
        scaleDown.start()
    }
}

/*
fun view2Drawable(view: View?): Drawable? {
    var mBitmapDrawable: BitmapDrawable? = null
    try { */
/* w  w  w .j a va2  s .c  o m*//*

        val newbmp: Bitmap = view2Bitmap(view)
        if (newbmp != null) {
            mBitmapDrawable = BitmapDrawable(newbmp)
        }
    } catch (e: java.lang.Exception) {
        e.printStackTrace()
    }
    return mBitmapDrawable
}
*/

fun HorizontalScrollView.scrollToRight() {
    val lastChild = getChildAt(childCount - 1)
    val right = lastChild.right + paddingRight
    val delta = right - (scrollX + width)
    smoothScrollBy(delta, 0)
}

@BindingAdapter("selectable")
fun TextView.bindSelectable(selectable: Boolean) {
    isSelected = selectable
}
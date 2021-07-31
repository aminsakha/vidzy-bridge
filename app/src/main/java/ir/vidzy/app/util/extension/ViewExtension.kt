package ir.vidzy.app.util.extension

import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.view.adapter.BaseRecyclerAdapter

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

fun View.dpToPx(dip: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dip.toFloat(), resources.displayMetrics)
        .toInt()

/**
 * Vidzy click listener
 */

fun View.setVidzyClickListener(clickListener: View.OnClickListener) {
    setOnClickListener(clickListener)
}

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

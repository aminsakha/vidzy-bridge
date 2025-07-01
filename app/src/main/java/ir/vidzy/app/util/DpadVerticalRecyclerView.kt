package ir.vidzy.app.util


import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import ir.kidzy.logger.Logger
import ir.vidzy.app.R

class DPadVerticalRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : RecyclerView(context, attrs, defStyle) {

    override fun focusSearch(focused: View?, direction: Int): View? {

        Logger.d(
            "focusSearch",
            "parent direction is $direction , curPos : ${focused}"
        )

        // Let the system decide first
        val nextFocus = super.focusSearch(focused, direction)

        if (direction == FOCUS_RIGHT || direction == FOCUS_LEFT && (focused is ConstraintLayout)) {
            val currentPosition = getChildAdapterPosition(focused ?: return null)
            val parentView = findViewHolderForAdapterPosition(currentPosition)?.itemView
            if (parentView != null && parentView is ConstraintLayout) {
                if (parentView.getViewById(R.id.videoList) is RecyclerView) {
                    val childView =
                        (parentView.getViewById(R.id.videoList) as RecyclerView).findViewHolderForAdapterPosition(
                            0
                        )
                    if (childView?.itemView?.isFocused != true) {
                        childView?.itemView?.requestFocus()
                        return null
                    } else {
                        return nextFocus
                    }
                }
            }
        }

        // Only intercept vertical directions
        if (direction == View.FOCUS_DOWN || direction == View.FOCUS_UP) {

            if (nextFocus ==null) return null

            if (nextFocus != null && isChildView(nextFocus)) {
                return nextFocus
            }

            // Optionally scroll and find next manually if not immediately available
            val currentPosition = getChildAdapterPosition(focused ?: return null)
            val nextPosition = when (direction) {
                View.FOCUS_DOWN -> currentPosition + 1
                View.FOCUS_UP -> currentPosition - 1
                else -> return null
            }

            if (nextPosition in 0 until (adapter?.itemCount ?: 0)) {
                smoothScrollToPosition(nextPosition)
                post {
                    val nextView = layoutManager?.findViewByPosition(nextPosition)
                    nextView?.requestFocus()
                }
            } else
                return super.focusSearch(focused, direction)

            return null // Returning null tells the system "I'll handle it myself"
        }

        return nextFocus
    }

    private fun isChildView(view: View?): Boolean {
        var parent = view?.parent
        while (parent is ViewGroup) {
            if (parent === this) return true
            parent = parent.parent
        }
        return false
    }

}
package ir.vidzy.app.util

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DPadGridRecyclerView
@JvmOverloads
constructor(context: Context, attrs: AttributeSet? = null, defStyle: Int = 0) :
    RecyclerView(context, attrs, defStyle) {

    override fun focusSearch(focused: View?, direction: Int): View? {
        val layoutManager =
            layoutManager as? GridLayoutManager ?: return super.focusSearch(focused, direction)
        val adapter = adapter ?: return super.focusSearch(focused, direction)

        if (focused == null) return super.focusSearch(focused, direction)

        val currentPosition = getChildAdapterPosition(focused)
        if (currentPosition == NO_POSITION) return super.focusSearch(focused, direction)

        val spanCount = layoutManager.spanCount
        val itemCount = adapter.itemCount

        val nextPosition =
            when (direction) {
                View.FOCUS_DOWN -> currentPosition + spanCount
                View.FOCUS_UP -> currentPosition - spanCount
                View.FOCUS_LEFT ->
                    if ((currentPosition + 1) % spanCount != 0) currentPosition + 1 else -1

                View.FOCUS_RIGHT ->
                    if (currentPosition % spanCount != 0) currentPosition - 1 else -1

                else -> -1
            }

        // Prevent out-of-bound navigation
        if (nextPosition >= itemCount) return focused

        if (nextPosition < 0) return super.focusSearch(focused, direction)

        // Scroll directly to the target position
        layoutManager.scrollToPositionWithOffset(nextPosition, 0)

        // Optional: post a focus request on the new item (delayed)
        post {
            val nextView = layoutManager.findViewByPosition(nextPosition)
            nextView?.requestFocus()
        }

        return focused
    }
}

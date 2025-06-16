
package ir.vidzy.app.util


import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.kidzy.logger.Logger

class DPadHorizontalRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : RecyclerView(context, attrs, defStyle) {

    override fun focusSearch(focused: View?, direction: Int): View? {
        Logger.d("focusSearch","focusSearch DPad HorizontalRecyclerView")

        val layoutManager = layoutManager as? LinearLayoutManager ?: return super.focusSearch(focused, direction)
        val adapter = adapter ?: return super.focusSearch(focused, direction)

        if (focused == null) return super.focusSearch(focused, direction)

        val currentPosition = getChildAdapterPosition(focused)
        if (currentPosition == NO_POSITION) return super.focusSearch(focused, direction)

        val itemCount = adapter.itemCount

        val nextPosition = when (direction) {
            View.FOCUS_LEFT -> currentPosition + 1
            View.FOCUS_RIGHT -> currentPosition - 1
            else -> -1
        }

        // Only handle horizontal directions, pass others to parent
        if ( direction == View.FOCUS_LEFT) {
            if (nextPosition < 0 || nextPosition >= itemCount) {
                return focused // Prevent jumping out
            }

            layoutManager.scrollToPositionWithOffset(nextPosition, 0)

            post {
                val nextView = layoutManager.findViewByPosition(nextPosition)
                nextView?.requestFocus()
            }

            return focused
        }

        // Allow vertical focus to bubble up
        return super.focusSearch(focused, direction)
    }

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        Logger.d("focusSearch","dispatchKeyEvent DPad HorizontalRecyclerView")
        return super.dispatchKeyEvent(event)
    }
}
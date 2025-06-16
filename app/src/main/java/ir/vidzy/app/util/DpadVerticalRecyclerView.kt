
package ir.vidzy.app.util


import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DPadVerticalRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : RecyclerView(context, attrs, defStyle) {

    override fun focusSearch(focused: View?, direction: Int): View? {
        val layoutManager = layoutManager as? LinearLayoutManager
        val adapter = adapter

        if (layoutManager == null || adapter == null || focused == null) {
            return super.focusSearch(focused, direction)
        }

        val currentPosition = getChildAdapterPosition(focused)
        if (currentPosition == NO_POSITION) return super.focusSearch(focused, direction)

        val itemCount = adapter.itemCount

        when (direction) {
            View.FOCUS_DOWN -> {
                val nextPosition = currentPosition + 1
                if (nextPosition >= itemCount) return focused // Block jumping out
                layoutManager.scrollToPositionWithOffset(nextPosition, 0)
                post {
                    layoutManager.findViewByPosition(nextPosition)?.requestFocus()
                }
                return focused
            }

            View.FOCUS_UP -> {
                val prevPosition = currentPosition - 1
                if (prevPosition < 0) return focused // Block jumping out
                layoutManager.scrollToPositionWithOffset(prevPosition, 0)
                post {
                    layoutManager.findViewByPosition(prevPosition)?.requestFocus()
                }
                return focused
            }

            // Let horizontal nav bubble up to parent
            /*View.FOCUS_LEFT, View.FOCUS_RIGHT -> return null*/
        }

        return super.focusSearch(focused, direction)
    }
}
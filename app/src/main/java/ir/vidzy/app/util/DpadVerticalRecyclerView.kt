
package ir.vidzy.app.util


import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DPadVerticalRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : RecyclerView(context, attrs, defStyle) {

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val focusedChild = focusedChild ?: return super.dispatchKeyEvent(event)

            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val nextFocus = focusSearch(focusedChild, View.FOCUS_DOWN)
                    if (nextFocus == null || nextFocus == this) {
                        // Reached end - manually scroll and request focus
                        val currentPos = getChildAdapterPosition(focusedChild)
                        if (currentPos < adapter?.itemCount?.minus(1) ?: 0) {
                            scrollToPosition(currentPos + 1)
                            post {
                                findViewHolderForAdapterPosition(currentPos + 1)
                                    ?.itemView?.requestFocus()
                            }
                            return true
                        }
                    }
                }

                KeyEvent.KEYCODE_DPAD_UP -> {
                    val prevFocus = focusSearch(focusedChild, View.FOCUS_UP)
                    if (prevFocus == null || prevFocus == this) {
                        val currentPos = getChildAdapterPosition(focusedChild)
                        if (currentPos > 0) {
                            scrollToPosition(currentPos - 1)
                            post {
                                findViewHolderForAdapterPosition(currentPos - 1)
                                    ?.itemView?.requestFocus()
                            }
                            return true
                        }
                    }
                }
            }
        }

        return super.dispatchKeyEvent(event)
    }
}
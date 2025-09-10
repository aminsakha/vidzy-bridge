package ir.vidzy.app.util

import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DPadHorizontalRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : RecyclerView(context, attrs, defStyle) {

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        if (event?.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (handleDpadNavigation(event.keyCode)) {
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun handleDpadNavigation(keyCode: Int): Boolean {
        val lm = layoutManager as? LinearLayoutManager ?: return false
        val adapter = adapter ?: return false
        val focusedChild = findFocus() ?: return false
        val currentPosition = getChildAdapterPosition(focusedChild)

        if (currentPosition == NO_POSITION) return false

        val nextPosition = calculateNextPosition(
            currentPosition,
            keyCode,
            lm.orientation,
            lm.reverseLayout
        )

        // Allow focus to leave RecyclerView at boundaries
        if (nextPosition < 0 ) {
            return false
        }

        val nextView = lm.findViewByPosition(nextPosition)
        if (nextView != null) {
            nextView.requestFocus()
        } else {
            lm.scrollToPositionWithOffset(nextPosition, 0)
            post {
                lm.findViewByPosition(nextPosition)?.requestFocus()
                if (findFocus() == null) focusedChild.requestFocus()
            }
        }
        return true
    }

    private fun calculateNextPosition(
        currentPosition: Int,
        keyCode: Int,
        orientation: Int,
        reverseLayout: Boolean
    ): Int {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (orientation == LinearLayoutManager.HORIZONTAL && !reverseLayout) {
                    currentPosition - 1
                } else {
                    currentPosition + 1
                }
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (orientation == LinearLayoutManager.HORIZONTAL && !reverseLayout) {
                    currentPosition + 1
                } else {
                    currentPosition - 1
                }
            }
            else -> -1
        }
    }
}
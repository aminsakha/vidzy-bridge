package ir.kidzyland.story.view.fragment

import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.util.messageHandler.PopupEvent
import ir.kidzyland.story.view.widget.Toaster

abstract class BaseFragment : Fragment() {

    abstract fun fragmentTag(): String

    /**
     * Check Visibility of fragment
     */
    fun isVisibleToUser(): Boolean = isUp && isSelected
    private var isUp: Boolean = true
    private var isSelected: Boolean = true


    /**
     * Show Toast only if fragment visible to the user
     */
    fun showMessage(event: PopupEvent?) {
        if (!isVisibleToUser())
            return

        activity?.apply {
            event?.showToast(this)
        }
    }

    /**
     * Update visibility status
     */
    override fun setMenuVisibility(menuVisible: Boolean) {
        super.setMenuVisibility(menuVisible)

        isSelected = menuVisible
        AppLog.d("$tag is selected ? $isSelected")
    }

    override fun onResume() {
        super.onResume()

        isUp = true
        AppLog.d("$tag onResumed")
    }

    override fun onPause() {
        super.onPause()

        isUp = false
        AppLog.d("$tag onPaused")
    }


    fun showToast(@StringRes textRes: Int) {
        activity?.let { it1 -> Toaster.message(it1, textRes) }
    }
}
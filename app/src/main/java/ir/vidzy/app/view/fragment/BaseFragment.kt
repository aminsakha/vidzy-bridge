package ir.vidzy.app.view.fragment

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.messageHandler.PopupEvent
import ir.vidzy.app.view.activity.LoginActivity
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class BaseFragment : Fragment() {

    abstract fun fragmentTag(): String

    /**
     * Check Visibility of fragment
     */
    fun isVisibleToUser(): Boolean = isUp && isSelected
    private var isUp: Boolean = true
    private var isSelected: Boolean = true


    /**
     * tv device flag
     */
    fun isTvDevice() = BuildConfig.FLAVOR == "tv"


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
    }

    override fun onResume() {
        super.onResume()

        isUp = true
    }

    override fun onPause() {
        super.onPause()

        isUp = false
    }


    fun showToast(@StringRes textRes: Int) {
        activity?.let { it1 -> Toaster.message(it1, textRes) }
    }

    fun showLoginActivity(
        context: Context,
        showToast: Boolean = true,
        notLoginText: String = this.getString(R.string.error_not_login),
        timeMillis: Long = 1500,
        activity: Activity? = null,
        finishLastActivity: Boolean = false
    ) {
        lifecycleScope.launch {
            if (showToast) {
                Toaster.mustLoginMessage(context, notLoginText)
                delay(timeMillis)
            }
            startActivity(Intent(context, LoginActivity::class.java))
            if (finishLastActivity)
                activity?.let {
                    it.finish()
                }

        }
    }
}

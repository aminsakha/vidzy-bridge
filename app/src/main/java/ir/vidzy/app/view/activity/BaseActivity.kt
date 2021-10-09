package ir.vidzy.app.view.activity

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

open class BaseActivity : AppCompatActivity() {

    companion object {
        // Deep Link Actions
        private const val ACTION_BUY_SUBSCRIPTION = "subscription"
    }

    var subscriptionSecondsLeft: Long = 0

    /**
     * Loading dialog
     */
    private var loadingDialog: DialogFragment? = null

    fun showLoadingDialog() {
        loadingDialog?.dismiss()
        loadingDialog = DialogManager.showLoadingDialog(this)
    }

    fun hideLoadingDialog() {
        loadingDialog?.dismiss()
    }


    /**
     * Show activity
     */
    fun showMainActivity() {
        if (isTaskRoot) {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }


    fun showLoginActivity(showToast: Boolean = true) {
        lifecycleScope.launch {
            if (showToast) {
                Toaster.message(this@BaseActivity, R.string.error_not_login)
                delay(1500)
            }
            startActivity(Intent(this@BaseActivity, LoginActivity::class.java))
        }
    }

    fun resetApp() {
        lifecycleScope.launch {
            val intent = Intent(this@BaseActivity, SplashActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    /**
     * Handle intent
     */
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        Logger.d("DeepLink -> $link")
        when {
            link.contains(ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                val secondsLeft = dataUri?.getQueryParameter("timeLeft")
                Toaster.message(this, R.string.subscription_plan_activated)
                secondsLeft?.let { subscriptionSecondsLeft = it.toLong() }
            }
        }
    }
}
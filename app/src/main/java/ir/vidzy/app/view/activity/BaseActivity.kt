package ir.vidzy.app.view.activity

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

open class BaseActivity : AppCompatActivity() {

    companion object {
        // Deep Link Actions
        private const val ACTION_CHARGE_WALLET = "wallet"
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

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            MusicManager.getInstance().resumeMusic()
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.getInstance().pauseMusic()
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
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    fun isSubscriptionActive(): Boolean = subscriptionSecondsLeft > 0

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {

        Logger.d("DeepLink -> $link")

        when {
            link.contains(ACTION_CHARGE_WALLET, ignoreCase = true) -> {
                val paid = dataUri?.getQueryParameter("paid")
                val secondsLeft = dataUri?.getQueryParameter("timeLeft")
                if (!paid.isNullOrEmpty() && paid == "True") {
                    Toaster.message(this, R.string.subscription_plan_activated)
                    secondsLeft?.let { subscriptionSecondsLeft = it.toLong() }
                } else {
                    Toaster.message(this, R.string.subscription_plan_not_activated)
                }
            }
        }
    }
}
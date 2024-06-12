package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.CollectionViewModel
import ir.vidzy.app.viewmodel.SettingViewModel
import ir.vidzy.app.viewmodel.UsageTimerViewModel
import ir.vidzy.domain.usecase.SettingRepositoryUseCase
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.system.exitProcess

open class BaseActivity : AppCompatActivity(), AudioManager.OnAudioFocusChangeListener {


    // Deep Link Actions
    companion object {
        const val ACTION_BUY_SUBSCRIPTION = "subscription"
        private const val ACTION_OPEN_FILM = "films"
        private const val ACTION_OPEN_SEASON = "episodes"
        private const val ACTION_OPEN_SERIAL = "seasons"
        private const val ACTION_EDIT_PROFILE = "profile"
        private const val ACTION_OPEN_SUBSCRIPTION = "users/subscription"

        private const val REDIRECT_URL_KEY = "redirectUrl"

        private const val TOAST_DELAY_TIME: Long = 1000
        const val DEEPLINK_DOMAIN = "kidzy.land"

    }

    /**
     * setting (timer)
     */
    val usageTimerViewModel: UsageTimerViewModel by viewModels()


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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

//        if (!BuildConfig.DEBUG)
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                val intent = CrashActivity.createIntent(
                    this@BaseActivity,
                    throwable.toString(),
                    getStackTrace(throwable)
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            exitProcess(0)
        }

        usageTimerViewModel.showEndingAppUsageInterval.observe(this) {
            if (it)
                Toaster.error(this, R.string.setting_usage_timer_is_coming)
        }
    }

    /**
     * Create stack trace from Throwable
     */
    private fun getStackTrace(throwable: Throwable): String {
        val stack = throwable.stackTrace
        val report = StringBuffer()
        for (item in stack) {
            report.append(item.toString())
            report.append("\r\n")
        }
        return report.toString()
    }


    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            MusicManager.getInstance().resumeMusic()
        }
        removeSystemUi(window)
        usageTimerViewModel.checkAppUsagePermission()
        Logger.d("tst", "onResume base")
        usageTimerViewModel.startResumeTime = System.currentTimeMillis() / 1000
    }

    override fun onPause() {
        super.onPause()
        MusicManager.getInstance().pauseMusic()
        usageTimerViewModel.calculateUsedUsageTime(System.currentTimeMillis() / 1000 - usageTimerViewModel.startResumeTime)
        Logger.d("tst", "onPause base")

    }

    override fun onBackPressed() {
        super.onBackPressed()
        usageTimerViewModel.usageTimerIsFinished.value?.let { isFinished ->
            if (isFinished) {
                finishAffinity()
            }
        }

    }

    /**
     * Show activity
     */
    fun showMainActivity() {
        if (isTaskRoot) {
            startActivity(Intent(this, MainActivity::class.java))
        }
        val returnIntent = Intent()
        setResult(Activity.RESULT_OK, returnIntent);
        finish()
    }

    /**
     * Show activity
     */
    fun finishLoginActivity(activityResultCode: Int) {
        if (isTaskRoot) {
            startActivity(Intent(this, MainActivity::class.java))
        }
        val returnIntent = Intent()
        setResult(activityResultCode, returnIntent);
        finish()
    }


    fun showLoginActivity(
        showToast: Boolean = true,
        notLoginText: String = this.getString(R.string.error_not_login),
        timeMillis: Long = 1500,
        activity: Activity? = null,
        finishLastActivity: Boolean = false
    ) {
        lifecycleScope.launch {
            if (showToast) {
                Toaster.mustLoginMessage(this@BaseActivity, notLoginText)
                delay(timeMillis)
            }
            startActivity(Intent(this@BaseActivity, LoginActivity::class.java))
            if (finishLastActivity)
                activity?.let {
                    it.finish()
                }

        }
    }

    fun showLoginActivityForResult(
        requestCode: Int
    ) {
        lifecycleScope.launch {

            val intent = Intent(this@BaseActivity, LoginActivity::class.java)
            startActivityForResult(intent, requestCode)

        }
    }


    fun resetApp() {
        lifecycleScope.launch {
            val intent = Intent(this@BaseActivity, SplashActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finish()
        }
    }

    override fun onAudioFocusChange(hasFocus: Int) {
        if (hasFocus <= 0) {
            // audio focus lost
            MusicManager.getInstance().pauseMusic()
        } else {
            MusicManager.getInstance().resumeMusic()
        }
    }

    fun handleDeepLink(
        link: String,
        dataUri: Uri? = null,
        buySubscriptionAction: (Unit) -> Unit,
    ) {
        when {
            link.contains(BaseActivity.ACTION_OPEN_SUBSCRIPTION, ignoreCase = true) -> {
                var subscriptionId: Long? = null
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                }

                SubscriptionActivity.showSubscription(
                    this,
                    redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                    selectedSubscriptionId = subscriptionId
                )
            }

            link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                buySubscriptionAction
            }

            link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SeasonActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SeasonActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SeasonActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SeasonActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                ProfileActivity.showProfile(this)
            }
        }
    }


}
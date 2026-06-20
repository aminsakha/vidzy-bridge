package ir.kidzyland.story.view.activity

import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import ir.kidzyland.story.App
import ir.kidzyland.story.R
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.removeSystemUi
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.MusicPreferenceViewModel
import ir.kidzyland.story.viewmodel.NightModeViewModel
import kotlin.system.exitProcess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class BaseActivity : AppCompatActivity(), AudioManager.OnAudioFocusChangeListener {

    abstract fun activityName(): String

    private var loadingDialog: DialogFragment? = null

    val nightModeViewModel: NightModeViewModel by viewModels()
    val musicPreferenceViewModel: MusicPreferenceViewModel by viewModels()

    fun showLoadingDialog() {
        loadingDialog?.dismiss()
        loadingDialog = DialogManager.showLoadingDialog(this)
    }

    fun hideLoadingDialog() {
        loadingDialog?.dismiss()
    }

    fun showLoginActivity(
        showToast: Boolean = true,
        finish: Boolean = false,
        notLoginText: String = this.getString(R.string.error_not_login),
    ) {
        lifecycleScope.launch {
            if (showToast) {
                Toaster.message(this@BaseActivity, notLoginText)
                delay(1000)
            }
            startActivity(Intent(this@BaseActivity, LoginActivity::class.java))
            if (finish) finish()
        }
    }

    fun showAppAccessUnavailableDialog() {
        DialogManager.showParandeMessageDialog(
            context = this,
            title = "",
            message = getString(R.string.app_access_unavailable_message),
            positiveButtonText = getString(R.string.button_exit_text),
            closeDialogWhenClickOutside = false,
            nightMode = isNightMode(),
            onPositive = { finishAffinity() },
        )
    }

    fun showLoginUnavailableDialog(onPositive: () -> Unit = {}) {
        DialogManager.showParandeMessageDialog(
            context = this,
            title = getString(R.string.feature_unavailable_title),
            message = getString(R.string.login_unavailable_message),
            positiveButtonText = getString(R.string.button_ok_text),
            closeDialogWhenClickOutside = false,
            nightMode = isNightMode(),
            onPositive = onPositive,
        )
    }

    fun showChallengeUnavailableDialog(onPositive: () -> Unit = {}) {
        DialogManager.showParandeMessageDialog(
            context = this,
            title = getString(R.string.feature_unavailable_title),
            message = getString(R.string.challenge_unavailable_message),
            positiveButtonText = getString(R.string.button_ok_text),
            closeDialogWhenClickOutside = false,
            nightMode = isNightMode(),
            onPositive = onPositive,
        )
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                startActivity(
                    CrashActivity.createIntent(
                        this@BaseActivity,
                        throwable.toString(),
                        getStackTrace(throwable),
                    )
                )
                exitProcess(0)
            } catch (e: Exception) {
                exitProcess(0)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        App.isApplicationUp = true
        if (
            !applicationContext.isMyServiceRunning(StoryPlaybackService::class.java) &&
                !musicPreferenceViewModel.isBackgroundMusicMuted()
        ) {
            MusicManager.getInstance().unMuteMusic()
        } else if (
            applicationContext.isMyServiceRunning(StoryPlaybackService::class.java) &&
                !musicPreferenceViewModel.isBackgroundMusicMuted()
        )
            MusicManager.getInstance().muteMusic()

        if (this.javaClass.simpleName != "SingleStoryActivity") {
            removeSystemUi(window)
        }

        nightModeViewModel.updateNightMode()
    }

    override fun onPause() {
        super.onPause()
        App.isApplicationUp = false
        MusicManager.getInstance().pauseMusic()
    }

    /** Show activity */
    fun showHomeActivity() {
        if (isTaskRoot) {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }

    fun isNightMode(): Boolean {
        return nightModeViewModel.isNightMode.value == true
    }

    /** Create stack trace from Throwable */
    private fun getStackTrace(throwable: Throwable): String {
        val stack = throwable.stackTrace
        val report = StringBuffer()
        for (item in stack) {
            report.append(item.toString())
            report.append("\r\n")
        }
        return report.toString()
    }

    override fun onAudioFocusChange(hasFocus: Int) {
        if (hasFocus <= 0) {
            // audio focus lost
            MusicManager.getInstance().pauseMusic()
        } else {
            if (!musicPreferenceViewModel.isBackgroundMusicMuted())
                MusicManager.getInstance().resumeMusic()
        }
    }
}

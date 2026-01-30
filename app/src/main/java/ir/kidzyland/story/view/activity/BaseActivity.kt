package ir.kidzyland.story.view.activity

import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import ir.kidzyland.story.App
import ir.kidzyland.story.R
import ir.kidzyland.story.playback.ui.service.MediaPlaybackService
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.removeSystemUi
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.MusicPreferenceViewModel
import ir.kidzyland.story.viewmodel.NightModeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

abstract class BaseActivity : AppCompatActivity(), AudioManager.OnAudioFocusChangeListener {

    abstract fun activityName(): String

    private var loadingDialog: DialogFragment? = null

    companion object {
        const val CRASH_LOG_TAG = "CRASH_LOG_TAG"
        const val CRASH_LOG_TAG = "CRASH_LOG_TAG"
    }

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
                delay(1500)
            }
            startActivity(Intent(this@BaseActivity, LoginActivity::class.java))
            if (finish)
                finish()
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
            Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
                try {
                    startActivity(
                        CrashActivity.createIntent(
                            this@BaseActivity,
                            throwable.toString(),
                            getStackTrace(throwable)
                        )
                    )
                    exitProcess(0)
                } catch (e: Exception) {
                    exitProcess(0)
                }
                Log.e(CRASH_LOG_TAG, getStackTrace(throwable))
            }
    }

    override fun onResume() {
        super.onResume()
        App.isApplicationUp = true
        if (!applicationContext.isMyServiceRunning(
                StoryPlaybackService::class.java
            ) && !musicPreferenceViewModel.isBackgroundMusicMuted()
        ) {
            MusicManager.getInstance().unMuteMusic()
        }
        else if (applicationContext.isMyServiceRunning(
                StoryPlaybackService::class.java
            )&& !musicPreferenceViewModel.isBackgroundMusicMuted())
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

    /**
     * Show activity
     */
    fun showHomeActivity() {
        if (isTaskRoot) {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }

    fun isNightMode(): Boolean {
        return nightModeViewModel.isNightMode.value == true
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
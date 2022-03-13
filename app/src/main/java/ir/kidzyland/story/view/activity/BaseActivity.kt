package ir.kidzyland.story.view.activity

import android.Manifest
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.karumi.dexter.Dexter
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import ir.kidzy.logger.Logger
import ir.kidzyland.story.App
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

open class BaseActivity : AppCompatActivity(), AudioManager.OnAudioFocusChangeListener {

    private var loadingDialog: DialogFragment? = null

    fun showLoadingDialog() {
        loadingDialog?.dismiss()
        loadingDialog = DialogManager.showLoadingDialog(this)
    }

    fun hideLoadingDialog() {
        loadingDialog?.dismiss()
    }

    fun showLoginActivity(showToast: Boolean = true,
                          finish: Boolean = false,
                          notLoginText: String = this.getString(R.string.error_not_login)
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

        // TODO Use if later
        //if (!BuildConfig.DEBUG)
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
        }

    }

    override fun onResume() {
        super.onResume()
        App.isApplicationUp = true
        lifecycleScope.launch {
            MusicManager.getInstance().resumeMusic()
        }
    }

    override fun onPause() {
        super.onPause()
        App.isApplicationUp = false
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

    /**
     * Permissions
     */

    fun checkForMemoryPermission(listener: MultiplePermissionsListener) {
        Dexter.withContext(this)
            .withPermissions(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            .withListener(listener)
            .check()
    }

    override fun onAudioFocusChange(hasFocus: Int) {
        if (hasFocus <= 0) {
            // audio focus lost
            MusicManager.getInstance().pauseMusic()
        } else {
            MusicManager.getInstance().resumeMusic()
        }
    }
}
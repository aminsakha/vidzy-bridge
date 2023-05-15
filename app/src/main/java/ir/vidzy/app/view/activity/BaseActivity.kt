package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

open class BaseActivity : AppCompatActivity(), AudioManager.OnAudioFocusChangeListener {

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

        if (!BuildConfig.DEBUG)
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
        timeMillis:Long = 1500,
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

}
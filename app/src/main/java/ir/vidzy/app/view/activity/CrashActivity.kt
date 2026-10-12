package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.feature.splash.SplashActivity
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.viewmodel.CrashViewModel

@AndroidEntryPoint
class CrashActivity : AppCompatActivity() {

    companion object {

        private const val CRASH_TITLE_EXTRA = "crashTitleExtra"
        private const val CRASH_STACKTRACE_EXTRA = "crashStacktraceExtra"

        fun createIntent(context: Context, title: String, stacktrace: String): Intent {
            val intent = Intent(context, CrashActivity::class.java)
            intent.putExtra(CRASH_TITLE_EXTRA, title)
            intent.putExtra(CRASH_STACKTRACE_EXTRA, stacktrace)
            return intent
        }
    }

    private val viewModel: CrashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crash)

        // Report once; recreation (e.g. rotation) must not resend the crash.
        if (savedInstanceState == null) intent.extras?.apply {
            val title = getString(CRASH_TITLE_EXTRA)
            val stacktrace = getString(CRASH_STACKTRACE_EXTRA)

            if (!TextUtils.isEmpty(title) && !TextUtils.isEmpty(stacktrace)) {
                viewModel.setCrashData(title!!, stacktrace!!)
            }
        }

        showDialog()
    }

    private fun showDialog() {
        DialogManager.showConfirmationDialog(
            this,
            getString(R.string.exception_catch_detail),
            onPositive = {
                val intent = Intent(this, SplashActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            },
            onNegative = { finish() },
        )
    }
}

package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.viewmodel.CrashViewModel

@AndroidEntryPoint
class CrashActivity : BaseActivity() {
    override fun activityName(): String = "CrashActivity"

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

        intent.extras?.apply {
            val title = getString(CRASH_TITLE_EXTRA)
            val stacktrace = getString(CRASH_STACKTRACE_EXTRA)

            if (!TextUtils.isEmpty(title) && !TextUtils.isEmpty(stacktrace)) {
                viewModel.setCrashData(title!!, stacktrace!!)
            }
        }

        showDialog()
    }

    private fun showDialog() {
        DialogManager.showConfirmationDialogNewDesign(
            context = this,
            message = getString(R.string.exception_catch_detail),
            onPositive = {
                this.resetApp()
            }, onNegative = {
                finish()
            },
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode()
        )
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(activityName())
    }
}
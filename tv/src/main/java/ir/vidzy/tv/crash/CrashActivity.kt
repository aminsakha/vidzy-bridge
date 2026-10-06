package ir.vidzy.tv.crash

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.tv.mainActivity.MainActivity

@AndroidEntryPoint
class CrashActivity : ComponentActivity() {

    companion object {
        private const val CRASH_STACKTRACE_EXTRA = "crashStacktraceExtra"
        private const val CRASH_TITLE_EXTRA = "crashTitleExtra"

        fun createIntent(context: Context, title: String, stacktrace: String): Intent {
            val intent = Intent(context, CrashActivity::class.java)
            intent.putExtra(CRASH_TITLE_EXTRA, title)
            intent.putExtra(CRASH_STACKTRACE_EXTRA, stacktrace)
            return intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        intent.extras?.apply {
            setContent {
                ProvideVidzyTheme {
                    val title = getString(CRASH_TITLE_EXTRA)
                    val stacktrace = getString(CRASH_STACKTRACE_EXTRA)
                    if (!title.isNullOrEmpty() && !stacktrace.isNullOrEmpty()) {
                        CrashScreen(title, stacktrace)
                    } else {
                        openAppAfterCrash()
                    }
                }
            }
        } ?: run {
            openAppAfterCrash()
        }
    }

    private fun openAppAfterCrash() {
        startActivity(
            Intent(this@CrashActivity, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProvideVidzyTheme {
        CrashScreen("Android", "")
    }
}
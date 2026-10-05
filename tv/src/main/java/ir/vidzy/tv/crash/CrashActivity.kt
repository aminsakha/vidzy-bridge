package ir.vidzy.tv.crash

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme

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
        setContent {
            ProvideVidzyTheme {
                intent.extras?.apply {
                    val title = getString(CRASH_TITLE_EXTRA)
                    val stacktrace = getString(CRASH_STACKTRACE_EXTRA)
                    if (!TextUtils.isEmpty(title) && !TextUtils.isEmpty(stacktrace)) {
                        CrashScreen(title!!, stacktrace!!)
                    } else {
                        finish()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProvideVidzyTheme {
        CrashScreen("Android", "")
    }
}
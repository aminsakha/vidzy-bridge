package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.viewmodel.CrashViewModel
import kotlin.system.exitProcess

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
        Thread.setDefaultUncaughtExceptionHandler { _, _ -> exitProcess(0) }

        intent.extras?.apply {
            val title = getString(CRASH_TITLE_EXTRA)
            val stacktrace = getString(CRASH_STACKTRACE_EXTRA)

            if (!TextUtils.isEmpty(title) && !TextUtils.isEmpty(stacktrace)) {
                viewModel.setCrashData(title!!, stacktrace!!)
            }
        }

        showCrashViewSafely()
    }

    private fun showCrashViewSafely() {
        try {
            val rootPadding = dp(24)
            val root =
                LinearLayout(this).apply {
                    gravity = Gravity.CENTER
                    setPadding(rootPadding, rootPadding, rootPadding, rootPadding)
                    setBackgroundColor(Color.TRANSPARENT)
                    setOnClickListener { closeApp() }
                }

            val card =
                LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(22), dp(18), dp(22), dp(18))
                    background =
                        GradientDrawable(
                            GradientDrawable.Orientation.TOP_BOTTOM,
                            intArrayOf(
                                Color.parseColor("#BCCEFF"),
                                Color.parseColor("#799EFF"),
                            ),
                        ).apply {
                            cornerRadius = dp(17).toFloat()
                        }
                    setOnClickListener {}
                }

            card.addView(
                TextView(this).apply {
                    gravity = Gravity.CENTER
                    text = getString(R.string.exception_catch_detail)
                    setTextColor(Color.parseColor("#26315E"))
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                    includeFontPadding = true
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    bottomMargin = dp(16)
                },
            )

            val actions =
                LinearLayout(this).apply {
                    gravity = Gravity.CENTER
                    orientation = LinearLayout.HORIZONTAL
                }

            actions.addView(
                createCrashButton(
                    text = getString(R.string.button_cancel_text),
                    colors = intArrayOf(Color.parseColor("#E678BA"), Color.parseColor("#DC429E")),
                    onClick = { closeApp() },
                ),
                LinearLayout.LayoutParams(dp(120), dp(48)).apply {
                    marginEnd = dp(10)
                },
            )

            actions.addView(
                createCrashButton(
                    text = getString(R.string.button_confirm_text),
                    colors = intArrayOf(Color.parseColor("#366DFF"), Color.parseColor("#DC429E")),
                    onClick = { resetApp() },
                ),
                LinearLayout.LayoutParams(dp(120), dp(48)),
            )

            card.addView(actions)

            root.addView(
                card,
                LinearLayout.LayoutParams(dp(430), ViewGroup.LayoutParams.WRAP_CONTENT),
            )

            setContentView(root)
        } catch (_: Throwable) {
            showFallbackCrashViewSafely()
        }
    }

    private fun createCrashButton(
        text: String,
        colors: IntArray,
        onClick: () -> Unit,
    ): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background =
                GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors).apply {
                    cornerRadius = dp(12).toFloat()
                }
            setOnClickListener { onClick() }
        }
    }

    private fun showFallbackCrashViewSafely() {
        try {
            val contentPadding = resources.getDimensionPixelSize(R.dimen.margin_padding_normal)
            val root =
                LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(contentPadding, contentPadding, contentPadding, contentPadding)
                }

            root.addView(
                TextView(this).apply {
                    gravity = Gravity.CENTER
                    text = getString(R.string.exception_catch_detail)
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )

            root.addView(
                Button(this).apply {
                    text = getString(R.string.button_confirm_text)
                    setOnClickListener { resetApp() }
                }
            )

            root.addView(
                Button(this).apply {
                    text = getString(R.string.button_cancel_text)
                    setOnClickListener { closeApp() }
                }
            )

            setContentView(root)
        } catch (_: Throwable) {
            closeApp()
        }
    }

    private fun closeApp() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                finishAndRemoveTask()
            } else {
                finishAffinity()
            }
            moveTaskToBack(true)
        } finally {
            Process.killProcess(Process.myPid())
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}

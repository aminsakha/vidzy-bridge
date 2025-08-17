package ir.vidzy.app.view.widget

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.databinding.WidgetToasterBinding
import ir.vidzy.app.util.extension.show
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object Toaster {

    private const val LONG_DELAY = 4000 // 4 seconds
    private const val SHORT_DELAY = 2000 // 2 seconds

    private var lastDuration: Long = 0
    private var lastTimeStamp: Long = 0
    private var toast: Toast? = null


    private fun show(
        context: Context,
        message: String,
        @DrawableRes iconRes: Int = R.drawable.ic_toast_info,
        @DrawableRes toasterBg: Int = R.drawable.bg_toaster,
        @ColorRes textColor: Int = R.color.white,
        duration: Int = Toast.LENGTH_SHORT,
        isFullScreen: Boolean = false
    ) {

        val now = System.currentTimeMillis()
        if (now < lastTimeStamp + lastDuration) {
            toast?.cancel()
        }
        lastTimeStamp = now

        when (duration) {
            Toast.LENGTH_SHORT -> lastDuration = SHORT_DELAY.toLong()
            Toast.LENGTH_LONG -> lastDuration = LONG_DELAY.toLong()
        }
        val binding: WidgetToasterBinding =
            WidgetToasterBinding.inflate(LayoutInflater.from(context))
        if (context is Activity)
            handleToastEdgeToEdge(binding.root, context)
        binding.toasterParent.setBackgroundResource(toasterBg)
        binding.toastMessage.text = message
        binding.toastMessage.setTextColor(context.resources.getColor(textColor))
        binding.toasterIcon.setImageResource(iconRes)

        if (context is Activity)
            context.window.addContentView(
                binding.root,
                ViewGroup.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
            )

        YoYo.with(Techniques.BounceInDown)
            .duration(500)
            .onStart {
                try {
                    binding.root.show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            .playOn(binding.root)


        CoroutineScope(Dispatchers.Main + SupervisorJob()).launch {
            delay(lastDuration)
            runCatching {
                YoYo.with(Techniques.FadeOutUp)
                    .duration(300)
                    .onEnd {
                        runCatching {
                            (binding.root.parent as? ViewGroup)?.removeView(binding.root)
                        }.onFailure {
                            it.printStackTrace()
                        }
                    }
                    .playOn(binding.root)
            }.onFailure {
                it.printStackTrace()
            }
        }
    }

    fun message(
        context: Context,
        @StringRes messageRes: Int,
        duration: Int = Toast.LENGTH_SHORT,
        isFullScreen: Boolean = false
    ) {
        show(
            context,
            context.getString(messageRes),
            duration = duration,
            isFullScreen = isFullScreen,
            textColor = R.color.primary_color_purple_500, toasterBg = R.drawable.bg_toaster_message
        )
    }

    fun message(
        context: Context,
        message: String,
        duration: Int = Toast.LENGTH_SHORT,
        isFullScreen: Boolean = false
    ) {
        show(
            context, message, duration = duration, isFullScreen = isFullScreen,
            textColor = R.color.primary_color_purple_500, toasterBg = R.drawable.bg_toaster_message
        )
    }

    fun error(
        context: Context,
        @StringRes messageRes: Int,
        duration: Int = Toast.LENGTH_LONG,
        isFullScreen: Boolean = false
    ) {
        show(
            context,
            context.getString(messageRes),
            iconRes = R.drawable.ic_toast_error,
            duration = duration, isFullScreen = isFullScreen
        )
    }

    fun error(
        context: Context,
        message: String,
        duration: Int = Toast.LENGTH_LONG,
        isFullScreen: Boolean = false
    ) {
        show(
            context,
            message,
            iconRes = R.drawable.ic_toast_error,
            duration = duration,
            isFullScreen = isFullScreen
        )
    }


    /**
     * Custom messages
     */

    fun exitMessage(context: Context) {
        show(
            context,
            context.getString(R.string.exit_description),
            iconRes = R.drawable.ic_toast_exit
        )
    }

    fun mustLoginMessage(
        context: Context, notLoginTxt: String = context.getString(R.string.error_not_login)
    ) {
        show(
            context,
            notLoginTxt,
            iconRes = R.drawable.ic_toast_login
        )
    }


    private fun handleToastEdgeToEdge(view: View, activity: Activity) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                activity.resources.getDimension(R.dimen.margin_padding_large).toInt(),
                systemBars.top,
                activity.resources.getDimension(R.dimen.margin_padding_large).toInt(),
                systemBars.bottom
            )
            insets
        }
    }

}
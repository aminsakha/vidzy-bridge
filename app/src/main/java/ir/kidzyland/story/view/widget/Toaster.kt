package ir.kidzyland.story.view.widget

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.WidgetToasterBinding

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
        duration: Int = Toast.LENGTH_SHORT,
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

        val binding = WidgetToasterBinding.inflate(LayoutInflater.from(context))

        binding.toasterParent.setBackgroundResource(toasterBg)
        binding.toastMessage.text = message
        binding.toasterIcon.setImageResource(iconRes)

        toast =
            Toast(context).apply {
                this.view = binding.root
                setGravity(
                    Gravity.TOP,
                    0,
                    context.resources.getDimensionPixelSize(R.dimen.margin_padding_large),
                )
                this.duration = duration
                show()
            }
    }

    fun message(
        context: Context,
        @StringRes messageRes: Int,
        @DrawableRes iconRes: Int,
        duration: Int = Toast.LENGTH_SHORT,
    ) {
        show(context, context.getString(messageRes), iconRes = iconRes, duration = duration)
    }

    fun message(
        context: Context,
        message: String,
        @DrawableRes iconRes: Int,
        duration: Int = Toast.LENGTH_SHORT,
    ) {
        show(context, message, iconRes = iconRes, duration = duration)
    }

    fun message(context: Context, @StringRes messageRes: Int, duration: Int = Toast.LENGTH_SHORT) {
        show(context, context.getString(messageRes), duration = duration)
    }

    fun message(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
        show(context, message, duration = duration)
    }

    fun error(context: Context, @StringRes messageRes: Int, duration: Int = Toast.LENGTH_LONG) {
        show(
            context,
            context.getString(messageRes),
            iconRes = R.drawable.ic_toast_error,
            duration = duration,
        )
    }

    fun error(context: Context, message: String, duration: Int = Toast.LENGTH_LONG) {
        show(context, message, iconRes = R.drawable.ic_toast_error, duration = duration)
    }

    fun exitMessage(context: Context) {
        show(
            context,
            context.getString(R.string.exit_description),
            iconRes = R.drawable.ic_toast_info,
        )
    }
}

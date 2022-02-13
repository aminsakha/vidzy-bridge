package ir.vidzy.app.view.widget

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.dpToPx
import kotlinx.android.synthetic.main.widget_toaster.view.*

object Toaster {

    private const val LONG_DELAY = 4000 // 4 seconds
    private const val SHORT_DELAY = 2000 // 2 seconds

    private var lastDuration: Long = 0
    private var lastTimeStamp: Long = 0
    private var toast: Toast? =null


    private fun show(
        context: Context,
        message: String,
        @DrawableRes iconRes: Int = R.drawable.ic_toast_info,
        @DrawableRes toasterBg: Int = R.drawable.bg_toaster,
        duration: Int = Toast.LENGTH_SHORT,
        isFullScreen : Boolean = false
    ) {

        val now = System.currentTimeMillis()
        var xOffset = 0
        if (now < lastTimeStamp + lastDuration) {
            toast?.cancel()
        }
        lastTimeStamp = now

        when (duration) {
            Toast.LENGTH_SHORT -> lastDuration = SHORT_DELAY.toLong()
            Toast.LENGTH_LONG -> lastDuration = LONG_DELAY.toLong()
        }
        val view: View = LayoutInflater.from(context).inflate(R.layout.widget_toaster, null)
        view.toasterParent.setBackgroundResource(toasterBg)
        view.toastMessage.text = message
        view.toasterIcon.setImageResource(iconRes)

        // add x offset to left of toast because os can't detect full screen flag and
        // show toast in center of screen
        xOffset = if(isFullScreen){
            context.resources.getDimensionPixelSize(R.dimen.margin_padding_xxNormal)
        }else{
            0
        }

        toast = Toast(context).apply {
            this.view = view
            setGravity(
                Gravity.TOP,
                xOffset,
                context.resources.getDimensionPixelSize(R.dimen.margin_padding_large)
            )
            this.duration = duration
            show()
        }
    }

    fun message(context: Context, @StringRes messageRes: Int, duration: Int = Toast.LENGTH_SHORT, isFullScreen : Boolean = false) {
        show(context, context.getString(messageRes), duration = duration, isFullScreen = isFullScreen)
    }

    fun message(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT, isFullScreen : Boolean = false) {
        show(context, message, duration = duration, isFullScreen = isFullScreen)
    }

    fun error(context: Context, @StringRes messageRes: Int, duration: Int = Toast.LENGTH_LONG, isFullScreen : Boolean = false) {
        show(
            context,
            context.getString(messageRes),
            iconRes = R.drawable.ic_toast_error,
            duration = duration
            , isFullScreen = isFullScreen
        )
    }

    fun error(context: Context, message: String, duration: Int = Toast.LENGTH_LONG, isFullScreen : Boolean = false) {
        show(context, message, iconRes = R.drawable.ic_toast_error, duration = duration, isFullScreen = isFullScreen)
    }


    /**
     * Custom messages
     */

    fun exitMessage(context: Context) {
        show(context, context.getString(R.string.exit_description), iconRes = R.drawable.ic_toast_exit)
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

}
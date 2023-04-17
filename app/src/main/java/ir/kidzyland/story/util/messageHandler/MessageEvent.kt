package ir.kidzyland.story.util.messageHandler

import android.content.Context
import android.text.TextUtils
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ir.kidzyland.story.view.widget.Toaster

class MessageEvent(text: String = "", @StringRes textRes: Int = 0, @DrawableRes iconRes: Int = 0) :
    PopupEvent(text, textRes, iconRes) {

    override fun showToast(context: Context) {
        when {
            !TextUtils.isEmpty(text) && iconRes > 0 -> Toaster.message(
                context,
                text,
                iconRes,
                Toast.LENGTH_SHORT
            )
            !TextUtils.isEmpty(text) && iconRes == 0 -> Toaster.message(
                context,
                text
            )
            textRes > 0 && iconRes > 0 -> Toaster.message(
                context,
                textRes,
                iconRes,
                Toast.LENGTH_SHORT
            )
            textRes > 0 && iconRes == 0 -> Toaster.message(
                context,
                textRes
            )
            else -> {}
        }
    }
}
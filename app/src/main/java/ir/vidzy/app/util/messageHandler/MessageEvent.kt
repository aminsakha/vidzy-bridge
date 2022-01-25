package ir.vidzy.app.util.messageHandler

import android.content.Context
import android.text.TextUtils
import android.widget.Toast
import androidx.annotation.StringRes
import ir.vidzy.app.view.widget.Toaster

class MessageEvent(text: String = "", @StringRes textRes: Int = 0) : PopupEvent(text, textRes) {

    override fun showToast(context: Context, isFullScreen : Boolean, duration: Int) {
        if (!TextUtils.isEmpty(text))
            Toaster.message(context, text, isFullScreen = isFullScreen, duration = duration)
        else if (textRes > 0)
            Toaster.message(context, textRes,isFullScreen = isFullScreen, duration = duration)
    }

}
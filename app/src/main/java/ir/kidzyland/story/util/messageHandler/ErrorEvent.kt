package ir.kidzyland.story.util.messageHandler

import android.content.Context
import android.text.TextUtils
import androidx.annotation.StringRes
import ir.kidzyland.story.view.widget.Toaster

class ErrorEvent(text: String = "", @StringRes textRes: Int = 0) : PopupEvent(text, textRes) {

    override fun showToast(context: Context) {
        if (!TextUtils.isEmpty(text))
            Toaster.error(context, text)
        else if (textRes > 0)
            Toaster.error(context, textRes)
    }

}
package ir.vidzy.app.util.messageHandler

import android.content.Context
import androidx.annotation.StringRes

abstract class PopupEvent(internal val text: String = "", @StringRes internal val textRes: Int = 0) {

    abstract fun showToast(context: Context, isFullScreen : Boolean = false)

}
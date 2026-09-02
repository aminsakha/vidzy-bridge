package ir.vidzy.app.util.messageHandler

import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes

abstract class PopupEvent(
    internal val text: String = "",
    @StringRes internal val textRes: Int = 0,
) {

    abstract fun showToast(
        context: Context,
        isFullScreen: Boolean = false,
        duration: Int = Toast.LENGTH_SHORT,
    )
}

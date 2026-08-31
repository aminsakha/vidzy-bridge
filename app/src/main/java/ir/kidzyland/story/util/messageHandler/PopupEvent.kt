package ir.kidzyland.story.util.messageHandler

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

abstract class PopupEvent(
    internal val text: String = "",
    @StringRes internal val textRes: Int = 0,
    @DrawableRes internal val iconRes: Int = 0,
) {

    abstract fun showToast(context: Context)
}

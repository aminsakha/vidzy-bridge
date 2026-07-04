package ir.vidzy.app.util.extension

import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import ir.vidzy.app.R

fun MaterialButton.disableButton() {
    setBackgroundColor(ContextCompat.getColor(context, R.color.gray200))
    setTextColor(ContextCompat.getColor(context, R.color.gray_disable))
    isEnabled = false
}

fun MaterialButton.enableButton() {
    setBackgroundColor(ContextCompat.getColor(context, R.color.primary_color_purple_500))
    setTextColor(ContextCompat.getColor(context, R.color.white))
    isEnabled = true
}

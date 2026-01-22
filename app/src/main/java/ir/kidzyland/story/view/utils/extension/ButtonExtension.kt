package ir.kidzyland.story.view.utils.extension

import com.google.android.material.button.MaterialButton
import ir.kidzyland.story.R

fun MaterialButton.disable() {
    setBackgroundResource(R.drawable.bg_button_disable)
    isEnabled = false
}

fun MaterialButton.enable(isGradientButton: Boolean = true) {
    if (isGradientButton)
        setBackgroundResource(R.drawable.bg_button_gradient_primary)
    else
        setBackgroundResource(R.drawable.bg_button_primary)
    isEnabled = true
}
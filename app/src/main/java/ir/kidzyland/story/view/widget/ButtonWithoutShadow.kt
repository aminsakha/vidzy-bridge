package ir.kidzyland.story.view.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.ViewCompat
import androidx.core.widget.TextViewCompat
import com.google.android.material.button.MaterialButton
import ir.kidzyland.story.R
import android.view.Gravity
import kotlin.math.max

class ButtonWithoutShadow @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = com.google.android.material.R.attr.materialButtonStyle,
) : MaterialButton(context, attrs, defStyleAttr) {

    init {
        val typedArray =
            context.obtainStyledAttributes(attrs, R.styleable.ImageButtonWithoutShadow)

        val backgroundDrawable =
            typedArray.getDrawable(R.styleable.ImageButtonWithoutShadow_ibws_backgroundDrawable)
        val textAppearance =
            typedArray.getResourceId(
                R.styleable.ImageButtonWithoutShadow_ibws_textAppearance,
                R.style.ButtonText,
            )

        typedArray.recycle()

        background = backgroundDrawable
            ?: AppCompatResources.getDrawable(context, R.drawable.bg_accept_confirm_dialog)
        backgroundTintList = null
        iconTint = null

        isAllCaps = false
        TextViewCompat.setTextAppearance(this, textAppearance)
        gravity = Gravity.CENTER
        iconGravity = ICON_GRAVITY_TEXT_START
        iconPadding = 0

        val widthAttr = attrs?.getAttributeValue(ANDROID_NS, "layout_width")
        val heightAttr = attrs?.getAttributeValue(ANDROID_NS, "layout_height")

        if (widthAttr == null || widthAttr == "wrap_content") {
            minimumWidth = max(minimumWidth, background?.intrinsicWidth ?: 0)
        }
        if (heightAttr == null || heightAttr == "wrap_content") {
            minimumHeight = max(minimumHeight, background?.intrinsicHeight ?: 0)
        }

        ViewCompat.setElevation(
            this,
            resources.getDimension(R.dimen.shadow_default_radius),
        )
    }

    companion object Companion {
        private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    }
}

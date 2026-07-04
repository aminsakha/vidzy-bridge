package ir.vidzy.app.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatDelegate
import ir.vidzy.app.R
import ir.vidzy.app.databinding.WidgetImageButtonBinding

class ImageButton : FrameLayout {

    private var buttonSize = ButtonSize.NORMAL
    private var icon = 0

    private var binding: WidgetImageButtonBinding =
        WidgetImageButtonBinding.inflate(LayoutInflater.from(context), this, true)

    constructor(context: Context) : super(context) {
        initialView()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        attrs?.let { handleAttribute(it) }
        initialView()
    }

    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int,
    ) : super(context, attrs, defStyleAttr) {
        attrs?.let { handleAttribute(it) }
        initialView()
    }

    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
    }

    private fun handleAttribute(attrs: AttributeSet) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.ImageButton)

        // icon
        icon = typedArray.getResourceId(R.styleable.ImageButton_ib_icon, 0)
        buttonSize = ButtonSize.values()[typedArray.getInt(R.styleable.ImageButton_ib_size, 1)]

        typedArray.recycle()
    }

    private fun initialView() {
        // icon
        binding.buttonImage.setImageResource(icon)
        setButtonSize(buttonSize)
    }

    /**
     * set icon size type
     *
     * @param size get SMALL, NORMALL or BIG
     * @return instance of ImageButton
     */
    fun setButtonSize(size: ButtonSize): ImageButton {
        val size =
            when (size) {
                ButtonSize.BIG -> {
                    resources.getDimensionPixelSize(R.dimen.image_button_big_size)
                }

                ButtonSize.SMALL -> {
                    resources.getDimensionPixelSize(R.dimen.image_button_small_size)
                }

                ButtonSize.MAIN_MENU -> {
                    resources.getDimensionPixelSize(R.dimen.image_button_main_menu_size)
                }

                else -> {
                    resources.getDimensionPixelSize(R.dimen.image_button_size)
                }
            }
        binding.iconParent.layoutParams.height = size
        binding.iconParent.layoutParams.width = size
        requestLayout()
        return this
    }

    /**
     * set a drawable resource as icon
     *
     * @param resourceId get drawable resource, R.drawable.something
     * @return instance of ImageButton
     */
    fun setIcon(@DrawableRes resourceId: Int): ImageButton {
        binding.buttonImage.setImageResource(resourceId)
        return this
    }

    fun getImageView(): ImageView = binding.buttonImage
}

enum class ButtonSize {
    SMALL,
    NORMAL,
    BIG,
    MAIN_MENU,
}

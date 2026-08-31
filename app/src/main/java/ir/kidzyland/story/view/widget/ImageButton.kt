package ir.kidzyland.story.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatDelegate
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.WidgetImageButtonBinding

class ImageButton : FrameLayout {

    private var buttonSize = ButtonSize.NORMAL
    private var icon = 0
    private var sizeSet = false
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
        buttonSize =
            ButtonSize.entries.toTypedArray()[typedArray.getInt(R.styleable.ImageButton_ib_size, 2)]
        typedArray.recycle()
    }

    private fun initialView() {
        // icon
        binding.buttonImage.setImageResource(icon)
        sizeSet = false // Reset the flag indicating that size has been set
    }

    /**
     * set icon size type
     *
     * @param size get SMALL, NORMALL or BIG
     * @return instance of ImageButton
     */
    private fun setButtonSize(size: ButtonSize): ImageButton {
        val tempSize: Int
        when (size) {
            ButtonSize.BIG -> {
                tempSize = resources.getDimensionPixelSize(R.dimen.image_button_big_size)
            }

            ButtonSize.SMALL -> {
                tempSize = resources.getDimensionPixelSize(R.dimen.image_button_small_size)
            }

            ButtonSize.TINY -> {
                tempSize = resources.getDimensionPixelSize(R.dimen.image_button_toolbar_tiny)
                setButtonImagePadding(
                    resources.getDimensionPixelSize(R.dimen.image_button_padding_tiny)
                )
            }

            else -> {
                tempSize = resources.getDimensionPixelSize(R.dimen.image_button_size)
            }
        }
        binding.iconParent.layoutParams.height = tempSize
        binding.iconParent.layoutParams.width = tempSize

        sizeSet = true // Flag indicating that size has been set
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

    override fun onFinishInflate() {
        super.onFinishInflate()
        // Now you can safely set the button size
        setButtonSize(buttonSize)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (!sizeSet && binding.iconParent.layoutParams != null) {
            val size: Int
            when (buttonSize) {
                ButtonSize.BIG -> {
                    size = resources.getDimensionPixelSize(R.dimen.image_button_big_size)
                }

                ButtonSize.SMALL -> {
                    size = resources.getDimensionPixelSize(R.dimen.image_button_small_size)
                }

                ButtonSize.TINY -> {
                    size = resources.getDimensionPixelSize(R.dimen.image_button_toolbar_tiny)
                    setButtonImagePadding(
                        resources.getDimensionPixelSize(R.dimen.image_button_padding_tiny)
                    )
                }

                else -> {
                    size = resources.getDimensionPixelSize(R.dimen.image_button_size)
                }
            }
            binding.iconParent.layoutParams.height = size
            binding.iconParent.layoutParams.width = size
        }
    }

    private fun setButtonImagePadding(paddingPX: Int) {
        binding.buttonImage.setPadding(paddingPX, paddingPX, paddingPX, paddingPX)
    }
}

enum class ButtonSize {
    TINY,
    SMALL,
    NORMAL,
    BIG,
}

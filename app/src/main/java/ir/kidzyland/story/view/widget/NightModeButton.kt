package ir.kidzyland.story.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatDelegate
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.WidgetNightModeButtonBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener


class NightModeButton : FrameLayout {
    private var text = ""
    private var selected = false

    private var binding: WidgetNightModeButtonBinding =
        WidgetNightModeButtonBinding.inflate(LayoutInflater.from(context), this, true)

    constructor(context: Context) : super(context) {
        initialView()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        attrs?.let { handleAttribute(it) }
        initialView()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        attrs?.let { handleAttribute(it) }
        initialView()
    }

    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
    }

    private fun handleAttribute(attrs: AttributeSet) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.NightModeButton)

        text = typedArray.getString(
            R.styleable.NightModeButton_text
        ).toString()

        selected = typedArray.getBoolean(R.styleable.NightModeButton_selected, false)

        typedArray.recycle()
    }

    private fun initialView() {
        binding.btnText.text = text
        selected(selected)
    }

    fun setOnClick(onClick: () -> Unit) {
        binding.btnParent.setStoryClickListener {
            selected = !selected
            selected(selected)
            onClick()
        }
    }

    fun selected(selected: Boolean): NightModeButton {
        if (selected) {
            binding.btnText.setBackgroundResource(R.drawable.bg_box_round_primary)
            binding.btnText.setTextColor(resources.getColor(R.color.white))
        } else {
            binding.btnText.setBackgroundResource(R.drawable.bg_box_round)
            binding.btnText.setTextColor(resources.getColor(R.color.primary_color_500))
        }
        return this
    }
}

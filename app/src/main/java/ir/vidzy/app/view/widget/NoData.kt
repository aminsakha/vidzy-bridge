package ir.vidzy.app.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import ir.vidzy.app.databinding.WidgetNoDataBinding
import ir.vidzy.app.util.extension.setVidzyClickListener

class NoData : FrameLayout {

    private var buttonClickListener: OnClickListener? = null

    private var bindig: WidgetNoDataBinding =
        WidgetNoDataBinding.inflate(LayoutInflater.from(context), this, true)

    constructor(context: Context?) : super(context!!) {
        initialView()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(
        context!!, attrs
    ) {
        initialView()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context!!, attrs, defStyleAttr
    ) {
        initialView()
    }

    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
    }

    private fun initialView() {
        bindig.btnNoDataAction.setVidzyClickListener {
            buttonClickListener?.onClick(bindig.btnNoDataAction)
        }
    }

    /**
     * Initialize NoData Component
     *
     * @param icon                txtIcon from material txtIcon font
     * @param title               text
     * @param buttonText          button text
     * @param buttonClickListener button click listener
     */
    fun setData(
        @DrawableRes icon: Int,
        @StringRes title: Int,
        @StringRes buttonText: Int,
        buttonClickListener: OnClickListener?
    ) {
        bindig.iconImageView.visibility = VISIBLE
        bindig.iconImageView.setImageResource(icon)
        bindig.txtTitle.text = context.getString(title)
        bindig.txtTitle.visibility = VISIBLE
        bindig.btnNoDataAction.text = context.getString(buttonText)
        bindig.btnNoDataAction.visibility = VISIBLE
        this.buttonClickListener = buttonClickListener
    }

    /**
     * @param icon                txtIcon from material txtIcon font
     * @param title               text
     */
    fun setData(@DrawableRes icon: Int, @StringRes title: Int) {
        bindig.iconImageView.visibility = VISIBLE
        bindig.iconImageView.setImageResource(icon)
        bindig.txtTitle.text = context.getString(title)
        bindig.txtTitle.visibility = VISIBLE
        bindig.btnNoDataAction.visibility = GONE
        buttonClickListener = null
    }

    /**
     * @param title               text
     * @param buttonText               button's text
     * @param buttonClickListener               Click listener
     */
    fun setData(
        @StringRes title: Int,
        @StringRes buttonText: Int,
        buttonClickListener: OnClickListener?
    ) {
        bindig.iconImageView.visibility = GONE
        bindig.txtTitle.text = context.getString(title)
        bindig.txtTitle.visibility = VISIBLE
        bindig.btnNoDataAction.text = context.getString(buttonText)
        bindig.btnNoDataAction.visibility = VISIBLE
        this.buttonClickListener = buttonClickListener
    }
}
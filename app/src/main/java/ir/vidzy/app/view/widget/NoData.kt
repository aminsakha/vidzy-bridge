package ir.vidzy.app.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.View.OnClickListener
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import ir.vidzy.app.R
import kotlinx.android.synthetic.main.widget_no_data.view.*

class NoData : FrameLayout {

    private var buttonClickListener: OnClickListener? = null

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
        View.inflate(context, R.layout.widget_no_data, this)
    }

    private fun initialView() {
        btnNoDataAction.setOnClickListener(OnClickListener { view: View? ->
            if (buttonClickListener != null) buttonClickListener!!.onClick(
                view
            )
        })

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
        iconImageView.visibility = VISIBLE
        iconImageView.setImageResource(icon)
        txtTitle.text = context.getString(title)
        txtTitle.visibility = VISIBLE
        btnNoDataAction.text = context.getString(buttonText)
        btnNoDataAction.visibility = VISIBLE
        this.buttonClickListener = buttonClickListener
    }

    /**
     * @param icon                txtIcon from material txtIcon font
     * @param title               text
     */
    fun setData(@DrawableRes icon: Int, @StringRes title: Int) {
        iconImageView.visibility = VISIBLE
        iconImageView.setImageResource(icon)
        txtTitle.text = context.getString(title)
        txtTitle.visibility = VISIBLE
        btnNoDataAction.visibility = GONE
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
        iconImageView.visibility = GONE
        txtTitle.text = context.getString(title)
        txtTitle.visibility = VISIBLE
        btnNoDataAction.text = context.getString(buttonText)
        btnNoDataAction.visibility = VISIBLE
        this.buttonClickListener = buttonClickListener
    }
}
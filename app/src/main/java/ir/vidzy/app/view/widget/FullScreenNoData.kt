package ir.vidzy.app.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.android.synthetic.main.widget_no_data.view.btnNoDataAction
import kotlinx.android.synthetic.main.widget_no_data.view.txtTitle
import kotlinx.android.synthetic.main.widget_no_data_fullscreen.view.*

class FullScreenNoData : FrameLayout {

    private var buttonClickListener: OnClickListener? = null
    private var backClickListener: OnClickListener? = null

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
        View.inflate(context, R.layout.widget_no_data_fullscreen, this)
    }

    private fun initialView() {
        btnNoDataAction.setVidzyClickListener {
            buttonClickListener?.onClick(btnNoDataAction)
        }

        btnBack.setVidzyClickListener {
            backClickListener?.onClick(btnBack)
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
        buttonClickListener: OnClickListener?,
        backClickListener: OnClickListener?,
        actionVisibility: Boolean = true
    ) {
        imgBackground.visibility = VISIBLE
        imgBackground.setImageResource(icon)
        txtTitle.text = context.getString(title)
        txtTitle.visibility = VISIBLE
        btnNoDataAction.text = context.getString(buttonText)
        this.buttonClickListener = buttonClickListener
        this.backClickListener = backClickListener
        if (actionVisibility)
            btnNoDataAction.visibility = VISIBLE
        else
            btnNoDataAction.visibility = INVISIBLE


    }
}
package ir.vidzy.app.view.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.databinding.WidgetNoDataBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show

class NoData : FrameLayout {

    private var buttonClickListener: OnClickListener? = null

    private var binding: WidgetNoDataBinding =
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
        binding.btnNoDataAction.setVidzyClickListener {
            buttonClickListener?.onClick(binding.btnNoDataAction)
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
        binding.iconImageView.visibility = VISIBLE
        binding.iconImageView.setImageResource(icon)
        binding.txtTitle.text = context.getString(title)
        binding.txtTitle.visibility = VISIBLE
        binding.btnNoDataAction.text = context.getString(buttonText)
        binding.btnNoDataAction.visibility = VISIBLE
        this.buttonClickListener = buttonClickListener
    }

    /**
     * @param icon                txtIcon from material txtIcon font
     * @param title               text
     */
    fun setData(@DrawableRes icon: Int, @StringRes title: Int) {
        binding.iconImageView.visibility = VISIBLE
        binding.iconImageView.setImageResource(icon)
        binding.txtTitle.text = context.getString(title)
        binding.txtTitle.visibility = VISIBLE
        binding.btnNoDataAction.visibility = GONE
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
        binding.iconImageView.visibility = GONE
        binding.txtTitle.text = context.getString(title)
        binding.txtTitle.visibility = VISIBLE
        binding.btnNoDataAction.text = context.getString(buttonText)
        binding.btnNoDataAction.visibility = VISIBLE
        this.buttonClickListener = buttonClickListener
    }


    /**
     * show noData with animation
     */

    fun showWithAnimation(duration: Long = 500) {
        this.show()
        YoYo.with(Techniques.FadeIn)
            .duration(duration)
            .playOn(this)
    }
}
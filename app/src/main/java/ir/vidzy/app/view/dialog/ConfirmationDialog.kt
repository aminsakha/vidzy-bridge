package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogConfirmationBinding
import ir.vidzy.app.util.extension.setVidzyClickListener

class ConfirmationDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onPositive: () -> Unit
    private lateinit var onNegative: () -> Unit

    private lateinit var binding: DialogConfirmationBinding

    @StringRes
    private var positiveButtonTextRes: Int? = null

    @StringRes
    private var negativeButtonTextRes: Int? = null

    fun setValues(
        message: String,
        @StringRes positiveButtonTextRes: Int? = R.string.button_confirm_text,
        @StringRes negativeButtonTextRes: Int? = R.string.button_cancel_text,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
    ): ConfirmationDialog {
        this.message = message
        this.positiveButtonTextRes = positiveButtonTextRes
        this.negativeButtonTextRes = negativeButtonTextRes
        this.onPositive = onPositive
        this.onNegative = onNegative
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = DialogConfirmationBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    private fun initView() =
        with(binding) {
            // set values
            dialogDescription.text = message

            try {
                dialogParent.postDelayed(
                    {
                        try {
                            YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
                        } catch (e: Exception) {
                        }
                    },
                    500,
                )
            } catch (e: Exception) {
            }

            positiveButtonTextRes?.let { baseDialog.btnPositive.text = getString(it) }
            negativeButtonTextRes?.let { baseDialog.btnNegative.text = getString(it) }

            // click listeners
            baseDialog.btnPositive.setVidzyClickListener {
                if (::onPositive.isInitialized) onPositive()
                dismiss()
            }

            baseDialog.btnNegative.setVidzyClickListener {
                if (::onNegative.isInitialized) onNegative()
                dismiss()
            }

            btnClose.setOnClickListener { dismiss() }
        }
}

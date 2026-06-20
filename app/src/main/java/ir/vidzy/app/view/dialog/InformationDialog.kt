package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogConfirmationBinding
import ir.vidzy.app.util.extension.gone

class InformationDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onPositive: () -> Unit
    private var onDismiss: (() -> Unit)? = null

    private lateinit var binding: DialogConfirmationBinding

    @StringRes
    private var positiveButtonTextRes: Int? = null

    fun setValues(
        message: String,
        @StringRes positiveButtonTextRes: Int? = R.string.button_confirm_text,
        onDismiss: (() -> Unit)?,
        onPositive: () -> Unit,
    ): InformationDialog {
        this.message = message
        this.positiveButtonTextRes = positiveButtonTextRes
        this.onDismiss = onDismiss
        this.onPositive = onPositive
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

            baseDialog.btnNegative.gone()
            positiveButtonTextRes?.let { baseDialog.btnPositive.text = getString(it) }

            showDialog(dialogParent)

            // click listeners
            baseDialog.btnPositive.setOnClickListener {
                onPositive()
                dismiss()
            }

            btnClose.setOnClickListener { dismiss() }
        }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss?.invoke()
    }
}

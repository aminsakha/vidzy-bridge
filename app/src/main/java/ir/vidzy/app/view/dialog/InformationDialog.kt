package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogConfirmationBinding
import ir.vidzy.app.util.extension.gone


class InformationDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onPositive: () -> Unit

    private lateinit var binding: DialogConfirmationBinding

    fun setValues(message: String, onPositive: () -> Unit): InformationDialog {
        this.message = message
        this.onPositive = onPositive
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogConfirmationBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogDescription.text = message

        binding.baseDialog.btnNegative.gone()

        showDialog(binding.dialogParent)

        //click listeners
        binding.baseDialog.btnPositive.setOnClickListener {
            onPositive()
            dismiss()
        }

    }

}
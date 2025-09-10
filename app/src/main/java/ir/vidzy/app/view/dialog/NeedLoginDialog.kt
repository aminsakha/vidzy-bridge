package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogNeedLoginBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class NeedLoginDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onCancelDialog: () -> Unit
    private lateinit var onAction: () -> Unit

    private lateinit var binding: DialogNeedLoginBinding

    fun setValues(
        message: String,
        onCancel: () -> Unit,
        onAction: () -> Unit,
    ): NeedLoginDialog {
        this.message = message
        this.onCancelDialog = onCancel
        this.onAction = onAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogNeedLoginBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        message?.let {
            binding.dialogDescription.text = this.message
        }

        showDialog(binding.dialogParent)

        //click listeners
        binding.btnAction.setVidzyClickListener {
            if (::onAction.isInitialized)
                onAction()
            dismiss()
        }

        binding.btnClose.setVidzyClickListener {
            if (::onCancelDialog.isInitialized)
                onCancelDialog()
            dismiss()
        }

    }
}
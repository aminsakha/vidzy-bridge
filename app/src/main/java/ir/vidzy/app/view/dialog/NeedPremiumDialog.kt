package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogNeedPremiumBinding
import ir.vidzy.app.util.extension.setVidzyClickListener

class NeedPremiumDialog : BaseDialog() {

    private var message: String? = null
    private var tittle: String? = null
    private lateinit var onCancelDialog: () -> Unit
    private lateinit var onAction: () -> Unit

    private lateinit var binding: DialogNeedPremiumBinding

    fun setValues(
        message: String,
        tittle: String,
        onCancel: () -> Unit,
        onAction: () -> Unit,
    ): NeedPremiumDialog {
        this.message = message
        this.onCancelDialog = onCancel
        this.onAction = onAction
        this.tittle = tittle
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogNeedPremiumBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.txtTittle.text = tittle
        binding.dialogDescription.text = message

        showDialog(binding.dialogParent)

        //click listeners
        binding.dialogBase.btnPositive.setVidzyClickListener {
            if (::onAction.isInitialized)
                onAction()
            dismiss()
        }

        binding.dialogBase.btnNegative.setVidzyClickListener {
            if (::onCancelDialog.isInitialized)
                onCancelDialog()
            dismiss()
        }

    }
}
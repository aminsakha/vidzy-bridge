package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogMustLogOutBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class MustLogOutDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onLogoutClicked: () -> Unit
    private lateinit var onDialogDismiss: () -> Unit

    private lateinit var binding: DialogMustLogOutBinding

    fun setValues(
        message: String,
        onLogout: () -> Unit,
        onDismiss: () -> Unit
    ): MustLogOutDialog {
        this.message = message
        this.onLogoutClicked = onLogout
        this.onDialogDismiss = onDismiss
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogMustLogOutBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogDescription.text = message

        showDialog(binding.dialogParent)

        //click listeners
        binding.logOutButton.setVidzyClickListener {
            if (::onLogoutClicked.isInitialized)
                onLogoutClicked()
            dismiss()
        }

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (::onDialogDismiss.isInitialized) {
            onDialogDismiss()
        }
    }

}
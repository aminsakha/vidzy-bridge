package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogLogOutBinding
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setVidzyClickListener


class LogOutDialog : BaseDialog() {


    private lateinit var binding: DialogLogOutBinding
    private lateinit var onRemoveClick: () -> Unit
    private lateinit var onActionClick: () -> Unit


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogLogOutBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()

    }

    private fun initViews() {
        if (::binding.isInitialized)
            binding.apply {

                btnClose.setVidzyClickListener {
                    dismiss()
                }

                binding.btnAction.setVidzyClickListener {
                    if (::onRemoveClick.isInitialized) {
                        onRemoveClick()
                        dismiss()
                    }
                }

                binding.logOutButton.setVidzyClickListener {
                    if (::onActionClick.isInitialized) {
                        onActionClick()
                        dismiss()
                    }
                }

            }
    }

    fun setValues(
        onActionClick: () -> Unit,
        onRemoveClick: () -> Unit,
    ): LogOutDialog {
        this.onRemoveClick = onRemoveClick
        this.onActionClick = onActionClick
        return this
    }


    override fun onResume() {
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onDestroyView() {
        if (getDialog() != null) {
            getDialog()?.setDismissMessage(null);
        }
        super.onDestroyView()

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }
}
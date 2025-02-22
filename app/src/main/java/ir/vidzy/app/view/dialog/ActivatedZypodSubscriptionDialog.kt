package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogActivatedZypodSubscriptionBinding
import ir.vidzy.app.databinding.DialogFactorBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.toCurrency


class ActivatedZypodSubscriptionDialog : BaseDialog() {


    private lateinit var binding: DialogActivatedZypodSubscriptionBinding
    private lateinit var onCloseClick: () -> Unit


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = DialogActivatedZypodSubscriptionBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()

    }

    private fun initViews() {
        if (::binding.isInitialized) binding.apply {

            btnClose.setVidzyClickListener {
                if (::onCloseClick.isInitialized) onCloseClick()
                dismiss()
            }

        }
    }

    fun setValues(
        onCloseClick: () -> Unit
    ): ActivatedZypodSubscriptionDialog {
        this.onCloseClick = onCloseClick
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
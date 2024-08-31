package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogFactorBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.toCurrency


class FactorDialog : BaseDialog() {


    private lateinit var binding: DialogFactorBinding
    private lateinit var onActionClick: () -> Unit
    private lateinit var onCloseClick: () -> Unit
    private lateinit var subscriptionModel: SubscriptionModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = DialogFactorBinding.inflate(inflater)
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

            btnSetVoucher.setVidzyClickListener {
                if (::onActionClick.isInitialized) onActionClick()
            }

            if (::subscriptionModel.isInitialized) {

                planNameTextView.text = "${subscriptionModel.name} : "
                planPriceTextView.text = buildString {
                    append(subscriptionModel.beforeDiscountPrice?.toCurrency())
                    append(getString(R.string.subscription_activity_toman))
                }
                subscriptionModel.let {
                    val discountPrice =
                        if (it.discountPrice != 0) it.discountPrice.toCurrency() else " 0 "
                    voucherTextView.text = it.discountPrice.toCurrency() + getString(R.string.subscription_activity_toman)

                    lastPriceTextView.text = buildString {
                        append(it.price.toCurrency())
                        append(getString(R.string.subscription_activity_toman))
                    }
                }
            }


        }
    }

    fun setValues(
        subscriptionModel: SubscriptionModel, onActionClick: () -> Unit, onCloseClick: () -> Unit
    ): FactorDialog {
        this.onActionClick = onActionClick
        this.onCloseClick = onCloseClick
        this.subscriptionModel = subscriptionModel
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
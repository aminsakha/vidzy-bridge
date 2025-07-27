package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogInvoiceBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.toCurrency


class InvoiceDialog : BaseDialog() {


    private lateinit var binding: DialogInvoiceBinding
    private lateinit var onActionClick: () -> Unit
    private lateinit var onCloseClick: () -> Unit
    private lateinit var subscriptionModel: SubscriptionModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = DialogInvoiceBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()

    }

    private fun initViews() = with(binding) {
        if (::binding.isInitialized) {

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
                    append(subscriptionModel.beforeDiscountPrice.toCurrency())
                    append(getString(R.string.subscription_activity_toman))
                }
                voucherTextView.text =
                    subscriptionModel.discountPrice.toCurrency() + getString(R.string.subscription_activity_toman)

                val taxPrice =
                    (subscriptionModel.price * subscriptionModel.taxRate).toInt()

                taxTextView.text = buildString {
                    append(taxPrice.toCurrency())
                    append(getString(R.string.subscription_activity_toman))
                }

                val lastPrice = subscriptionModel.price + taxPrice

                lastPriceTextView.text = buildString {
                    append(lastPrice.toCurrency())
                    append(getString(R.string.subscription_activity_toman))
                }

            }


        }
    }

    fun setValues(
        subscriptionModel: SubscriptionModel, onActionClick: () -> Unit, onCloseClick: () -> Unit
    ): InvoiceDialog {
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
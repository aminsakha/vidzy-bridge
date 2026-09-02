package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogInvoiceBinding
import ir.vidzy.app.model.SubscriptionUiModel
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.toCurrency

class InvoiceDialog : BaseDialog() {

    private lateinit var binding: DialogInvoiceBinding
    private lateinit var onActionClick: () -> Unit
    private lateinit var onCloseClick: () -> Unit
    private lateinit var subscriptionUiModel: SubscriptionUiModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = DialogInvoiceBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
    }

    private fun initViews() =
        with(binding) {
            if (::binding.isInitialized) {

                btnClose.setVidzyClickListener {
                    if (::onCloseClick.isInitialized) onCloseClick()
                    dismiss()
                }

                btnSetVoucher.setVidzyClickListener {
                    if (::onActionClick.isInitialized) onActionClick()
                }

                if (::subscriptionUiModel.isInitialized) {

                    planNameTextView.text = "${subscriptionUiModel.name} : "
                    planPriceTextView.text = buildString {
                        append(subscriptionUiModel.beforeDiscountPrice.toCurrency())
                        append(getString(R.string.subscription_activity_toman))
                    }
                    voucherTextView.text =
                        subscriptionUiModel.discountPrice.toCurrency() +
                                getString(R.string.subscription_activity_toman)

                    val taxPrice = (subscriptionUiModel.price * subscriptionUiModel.taxRate).toInt()

                    taxTextView.text = buildString {
                        append(taxPrice.toCurrency())
                        append(getString(R.string.subscription_activity_toman))
                    }

                    val lastPrice = subscriptionUiModel.price + taxPrice

                    lastPriceTextView.text = buildString {
                        append(lastPrice.toCurrency())
                        append(getString(R.string.subscription_activity_toman))
                    }
                }
            }
        }

    fun setValues(
        subscriptionUiModel: SubscriptionUiModel,
        onActionClick: () -> Unit,
        onCloseClick: () -> Unit,
    ): InvoiceDialog {
        this.onActionClick = onActionClick
        this.onCloseClick = onCloseClick
        this.subscriptionUiModel = subscriptionUiModel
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
            getDialog()?.setDismissMessage(null)
        }
        super.onDestroyView()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }
}

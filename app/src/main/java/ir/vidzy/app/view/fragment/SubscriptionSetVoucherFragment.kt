package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.toCurrency
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_voucher.btnPayFactor
import kotlinx.android.synthetic.main.fragment_subscription_voucher.lastPriceTextView
import kotlinx.android.synthetic.main.fragment_subscription_voucher.planImage
import kotlinx.android.synthetic.main.fragment_subscription_voucher.planNameTextView
import kotlinx.android.synthetic.main.fragment_subscription_voucher.planPriceTextView
import kotlinx.android.synthetic.main.fragment_subscription_voucher.voucherTextView

class SubscriptionSetVoucherFragment : BaseFragment() {

    override fun fragmentTag(): String = " SetVoucherFragment"

    private lateinit var viewModel: SubscriptionViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(SubscriptionViewModel::class.java)
        return inflater.inflate(R.layout.fragment_subscription_voucher, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    private fun initView() {

        setPrices()

        btnPayFactor.setVidzyClickListener {
            activity?.apply {
                viewModel.payThePrice(
                    false,
                    "",
                    this,
                    activityResultRegistry,
                    viewModel.getSelectedPlan()?.voucher
                )
            }
        }
    }

    private fun setPrices() {
        planImage.loadImage(viewModel.getSelectedPlan()?.imageHash)
        planNameTextView.text = "${viewModel.selectedPlanName()} : "
        planPriceTextView.text =
            buildString {
                append(viewModel.getSelectedPlan()?.beforeDiscountPrice?.toCurrency())
                append("  تومان ")
            }
        viewModel.getSelectedPlan()?.let {
            val discountPrice = if (it.discountPrice != 0) it.discountPrice.toCurrency() else " 0 "
            voucherTextView.text = it.discountPrice.toCurrency() + " تومان "

            lastPriceTextView.text = buildString {
                append(it.price.toCurrency())
                append("  تومان ")
            }
        }

    }


}
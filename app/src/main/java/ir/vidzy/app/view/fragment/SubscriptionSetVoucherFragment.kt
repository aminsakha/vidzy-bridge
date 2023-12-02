package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.toCurrency
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_voucher.btnPayFactor
import kotlinx.android.synthetic.main.fragment_subscription_voucher.factorHolder
import kotlinx.android.synthetic.main.fragment_subscription_voucher.lastPriceTextView
import kotlinx.android.synthetic.main.fragment_subscription_voucher.planImage
import kotlinx.android.synthetic.main.fragment_subscription_voucher.planNameTextView
import kotlinx.android.synthetic.main.fragment_subscription_voucher.planPriceTextView
import kotlinx.android.synthetic.main.fragment_subscription_voucher.voucherPriceHolder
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
        initObservers()
    }

    private fun initView() {

        when (viewModel.selectedBackgroundColor) {
            0 -> factorHolder.setBackgroundResource(R.drawable.bg_subscription_plan_pink)
            1 -> factorHolder.setBackgroundResource(R.drawable.bg_subscription_plan_blue)
            2 -> factorHolder.setBackgroundResource(R.drawable.bg_subscription_yellow)
        }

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
        planNameTextView.text = viewModel.selectedPlanName()
        planPriceTextView.text = viewModel.getSelectedPlan()?.beforeDiscountPrice?.toCurrency()
        viewModel.getSelectedPlan()?.let {
            if (it.discountPrice != 0) {
                voucherPriceHolder.show()
                voucherTextView.show()
                voucherTextView.text =
                    it.discountPrice.toCurrency()
            } else {
                voucherPriceHolder.gone()
                voucherTextView.gone()
            }
            lastPriceTextView.text = it.price.toCurrency()
        }

    }

    private fun initObservers() {
        /*        viewModel.pricesChanged.observe(viewLifecycleOwner) { hasChanged ->
                    if (hasChanged) {
                        setPrices()
                    }
                }*/
    }


}
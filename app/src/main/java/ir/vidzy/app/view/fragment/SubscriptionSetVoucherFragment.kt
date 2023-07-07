package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_voucher.*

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

        setPrices()
        btnSetVoucher.setVidzyClickListener {
            if (BuildConfig.FLAVOR == SubscriptionActivity.MYKET_VERSION)
                context?.let {
                    Toaster.message(
                        it,
                        messageRes = R.string.subscription_do_not_use_myket_market,
                        Toast.LENGTH_LONG,
                        false
                    )
                }
            else
                viewModel.checkVoucher(edtVoucher.text.toString())
        }

        btnPayFactor.setVidzyClickListener {
            activity?.apply {
                viewModel.payThePrice(
                    false,
                    "",
                    this,
                    activityResultRegistry
                )
            }
        }
    }

    private fun setPrices() {
        txtSubscriptionPrice.text = viewModel.price.toCurrency()
        txtSubscriptionTotal.text = viewModel.total.toCurrency()
        if (viewModel.discountPrice != 0) {
            voucherInformation.show()
            voucherInformation.text =
                "${viewModel.discountPrice.toCurrency()} تومان از مبلغ قابل پرداخت شما کم شد."
        } else {
            voucherInformation.gone()
        }
    }

    private fun initObservers() {
        viewModel.pricesChanged.observe(viewLifecycleOwner) { hasChanged ->
            if (hasChanged) {
                setPrices()
            }
        }
    }


}
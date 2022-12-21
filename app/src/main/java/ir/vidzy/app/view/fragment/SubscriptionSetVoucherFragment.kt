package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.bold
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.activity.SubscriptionActivity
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

    private fun hideVoucherView() {
        voucherTextView.gone()
        voucherParent.gone()
    }

    private fun initView() {

        if (BuildConfig.FLAVOR == SubscriptionActivity.MYKET_VERSION)
            hideVoucherView()

        setPrices()
        btnSetVoucher.setVidzyClickListener { viewModel.checkVoucher(edtVoucher.text.toString()) }
    }

    private fun setPrices() {
        txtSubscriptionPrice.text = viewModel.price.toCurrency()
        txtSubscriptionTax.text = viewModel.tax.toCurrency()
        txtSubscriptionTotal.text = viewModel.total.toCurrency()
    }

    private fun initObservers() {
        viewModel.pricesChanged.observe(viewLifecycleOwner) { hasChanged ->
            if (hasChanged) {
                setPrices()
            }
        }
    }


}
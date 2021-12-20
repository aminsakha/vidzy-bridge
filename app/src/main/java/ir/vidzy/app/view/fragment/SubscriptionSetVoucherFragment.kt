package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.*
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
        viewModel.getCredit()
        initView()
        initObservers()
    }

    private fun initView() {
        setPrices()
        btnSetVoucher.setVidzyClickListener { viewModel.checkVoucher(edtVoucher.text.toString()) }

        activity?.apply {
            if (isBazaarVersion) {
                walletCredit.text = getString(
                    R.string.subscription_credit_wallet, viewModel.walletCredit.toString()
                )
                walletCredit.show()
                txtWalletCredit.show()
            } else {
                walletCredit.gone()
                txtWalletCredit.gone()
            }
        }
    }

    private fun setPrices() {
        txtSubscriptionPrice.text = viewModel.price
        txtSubscriptionTax.text = viewModel.tax
        txtSubscriptionTotal.text = viewModel.total
    }

    private fun initObservers() {
        viewModel.pricesChanged.observe(viewLifecycleOwner) { hasChanged ->
            if (hasChanged) {
                setPrices()
            }
        }

        viewModel.paymentIsSuccessful.observe(viewLifecycleOwner) {
            if (it) {
                val newCredit =
                    viewModel.walletCredit.minus(viewModel.total.toLong()).toString()
                walletCredit.text = getString(
                    R.string.subscription_credit_wallet, newCredit
                )
            }
        }
    }


}
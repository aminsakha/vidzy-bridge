package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.openUrlInChromeTab
import ir.vidzy.app.viewmodel.SubscriptionViewModel

class SubscriptionSetVoucherFragment  : BaseFragment() {

    override fun fragmentTag(): String = " SetVoucherFragment"

    private lateinit var viewModel: SubscriptionViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel =  ViewModelProvider(requireActivity()).get(SubscriptionViewModel::class.java)
        return inflater.inflate(R.layout.fragment_subscription_voucher, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initObservers()


    }

    private fun initObservers() {
        viewModel.paymentUrl.observe(viewLifecycleOwner) { url ->
            url?.let {
                activity?.openUrlInChromeTab(url)
            } ?: kotlin.run {

            }
        }
    }

}
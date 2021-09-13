package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.openUrlInChromeTab
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.view.fragment.*
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.activity_subscription.*

@AndroidEntryPoint
class SubscriptionActivity : BaseActivity() {

    private val viewModel: SubscriptionViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_subscription)

        initView()
        initObserver()
    }

    private fun initView() {
        btnSubscriptionAction.setVidzyClickListener {
            when {
                //TODO: change this
                viewModel.isSelectPlanState() -> viewModel.requestForPaymentUrl()
                viewModel.isSetVoucherState() -> viewModel.requestForPaymentUrl()
            }
        }

        btnSubscriptionClose.setVidzyClickListener {
            finish()
        }

        btnBack.setVidzyClickListener{
            onBackPressed()
        }
    }

    fun setActionButtonText(title: String) {
        btnSubscriptionAction.text = title
    }

    private fun initObserver() {
        viewModel.currentState.observe(this) { state ->
            when(state) {
                SubscriptionViewModel.SubscriptionState.SELECT_PLAN -> showSelectPlanFragment()
                SubscriptionViewModel.SubscriptionState.SET_VOUCHER -> showSetVoucherFragment()
            }

            if (viewModel.isSelectPlanState()) {
                viewModel.selectedPlanName()?.let {
                    setActionButtonText(getString(R.string.subscription_plan_selected, it))
                } ?: kotlin.run {
                    setActionButtonText(getString(R.string.subscription_plan_button_title))
                }
            } else {
                setActionButtonText(getString(R.string.subscription_voucher_action_button))
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }

        viewModel.paymentUrl.observe(this) { url ->
            url?.let {
                openUrlInChromeTab(url)
            } ?: kotlin.run {
                finish()
            }
        }
    }

    /**
     * Fragments
     */

    private fun showSelectPlanFragment(){
        showFragment(SubscriptionSelectPlanFragment())
    }

    private fun showSetVoucherFragment(){
        showFragment(SubscriptionSetVoucherFragment())
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.subscriptionContentFrame)
    }


    override fun onBackPressed() {
        handleBackPressed()
    }

    private fun handleBackPressed() {
        when {
            viewModel.isSelectPlanState() -> {
                finish()
            } else -> {
            viewModel.backToTheLastState()
        }
        }
    }

}
package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.isBazaarVersion
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.SubscriptionSelectPlanFragment
import ir.vidzy.app.view.fragment.SubscriptionSetVoucherFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.activity_subscription.*

@AndroidEntryPoint
class SubscriptionActivity : BaseActivity() {

    private val viewModel: SubscriptionViewModel by viewModels()

    companion object {
        private const val EXTRA_REDIRECT_URL = "redirect_url_extra"
        private const val EXTRA_SELECTED_ID = "selected_id_extra"
        private const val ENTITY_ID = "entityId"
        const val PLAYSTORE_VERSION = "playstore"


        fun showSubscription(
            context: Context,
            redirectUrl: String,
            selectedSubscriptionId: Long? = null,
            entityId: String = ""
        ) {
            val intent = Intent(context, SubscriptionActivity::class.java)
            intent.putExtra(EXTRA_SELECTED_ID, selectedSubscriptionId)
            intent.putExtra(EXTRA_REDIRECT_URL, redirectUrl)
            intent.putExtra(ENTITY_ID, entityId)
            context.startActivity(intent)
        }

    }

    private fun handleIntentData() {
        // get game data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_REDIRECT_URL)) {
                viewModel.redirectUrl = getString(EXTRA_REDIRECT_URL)
                viewModel.initialSelectedSubscription = getLong(EXTRA_SELECTED_ID)
            }
            if (containsKey(ENTITY_ID))
                viewModel.entityId = getString(ENTITY_ID)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_subscription)

        initView()
        handleIntentData()
        initObserver()
    }

    private fun initView() {
        btnSubscriptionAction.setVidzyClickListener {
            when {
                viewModel.isSelectPlanState() -> viewModel.showSetVoucherState(
                    viewModel.getProductId(),
                    this,
                    activityResultRegistry
                )
                viewModel.isSetVoucherState() -> viewModel.payThePrice(
                    false,
                    "",
                    this,
                    activityResultRegistry
                )
            }
        }

        btnSubscriptionClose.setVidzyClickListener {
            finish()
        }

        btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    fun setActionButtonText(title: String) {
        btnSubscriptionAction.text = title
    }

    private fun initObserver() {

        viewModel.getMarketPurchaseToken().observe(this) {
            it?.let { token ->
                if (token.isNotEmpty())
                    viewModel.handleMarketPurchaseVerification(this, it)
            }
        }

        viewModel.marketConsumptionCompleted.observe(this){
            if (it){
                DialogManager.showInformationDialog(
                    this,
                    getString(R.string.subscription_purchase_successful)
                ) {
                    finish()
                }
            }
        }

        viewModel.currentState.observe(this) { state ->
            when (state) {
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

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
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

        viewModel.notLoggedIn.observe(this) { notLoggin ->
            if (notLoggin) {
                viewModel.setSelectedPlan(null)
                setActionButtonText(getString(R.string.subscription_plan_button_title))
                showLoginActivity(true)
            }
        }

        viewModel.paymentUrl.observe(this) { url ->
            url?.let {
                if (!isBazaarVersion || viewModel.paidByWallet) {
                    openUrlInBrowser(url)
                    finish()
                } else
                    viewModel.payThePrice(
                        true,
                        "",
                        this,
                        activityResultRegistry
                    ) // send payment link to the parent's phone
            }
        }

        viewModel.paymentIsSuccessful.observe(this) { isSuccessful ->
            if (isSuccessful) {
                DialogManager.showInformationDialog(
                    this,
                    getString(R.string.subscription_payment_link_send_to_parent)
                ) {
                    finish()
                }
            }
        }

    }

    /**
     * Fragments
     */

    private fun showSelectPlanFragment() {
        showFragment(SubscriptionSelectPlanFragment())
    }

    private fun showSetVoucherFragment() {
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
            }
            else -> {
                viewModel.backToTheLastState()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadSubscriptionsPlans()
        if (viewModel.hasSubscription()) {
            Toaster.message(this, R.string.subscription_not_end, Toast.LENGTH_LONG)
            finish()
        }
    }

/*
    private fun initializeBazaar() {
        val bazaarRSAKey =
            "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwDMBNyPaH/nWeq5XeXJH0HgYxCYo51GMgDIFa3zv8X6dWnBiJCM6HioFcz4fqAUBrQB4tWwDU9GIAqb6IQYw2RawMDnqHA1Gy9d+w9tXf6rsoRdm1lcvlexObqtuGuom0tCV/WLMLPiyY11ScxR4IIUPLNosyUaEH65mSl/8kd1kSRLYwxu/SY2USuOuFaBVoSDT31DOmZaWwkIJOvHL+w3+7g93XZLEsi5U7Wtp5ECAwEAAQ=="
        val localSecurityCheck = SecurityCheck.Enable(rsaPublicKey = bazaarRSAKey)
        val paymentConfiguration = PaymentConfiguration(localSecurityCheck = localSecurityCheck)
        val payment = Payment(context = this, config = paymentConfiguration)

        val paymentConnection = payment.connect {
            connectionSucceed {
                Log.d("initializeBazaar", "connectionSucceed: ")

                val purchaseRequest = PurchaseRequest(
                    productId = "kidzy_vidzy_789",
                    payload = "kidzy_vidzy"
                )

                payment.purchaseProduct(activityResultRegistry, purchaseRequest) {
                    purchaseFlowBegan {
                        Log.d("initializeBazaar", "purchaseFlowBegan")
                    }
                    failedToBeginFlow { throwable ->
                        Log.d("initializeBazaar", "failedToBeginFlow")
                    }
                    purchaseSucceed { purchaseEntity ->
                        Log.d("initializeBazaar", "purchaseSucceed")
                    }
                    purchaseCanceled {
                        Log.d("initializeBazaar", "purchaseCanceled")
                    }
                    purchaseFailed { throwable ->
                        Log.d("initializeBazaar", "purchaseFailed")
                    }
                }

                payment.getPurchasedProducts {
                    querySucceed { purchasedProducts ->
                        for (purchaseInfo in purchasedProducts)
                            Log.d("initializeBazaar", "${purchaseInfo.purchaseToken}: ")
                    }
                    queryFailed { throwable ->
                        Log.d("initializeBazaar", "connectionSucceed: ")
                    }
                }
            }
            connectionFailed { throwable ->
                Log.d("initializeBazaar", "throwable   :  ${throwable.message}")
            }
            disconnected {
                Log.d("initializeBazaar", "disconnected  ")
            }
        }


    }
*/

    override fun onDestroy() {
//        paymentConnection.disconnect()
        super.onDestroy()
    }

}
package ir.vidzy.app.view.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import com.farsitel.bazaar.BazaarClientProxy
import com.farsitel.bazaar.ILoginCheckService
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.extension.isBazaarVersion
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.SubscriptionPremiumServicesFragment
import ir.vidzy.app.view.fragment.SubscriptionSelectPlanFragment
import ir.vidzy.app.view.fragment.SubscriptionSetVoucherFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.activity_subscription.*


@AndroidEntryPoint
class SubscriptionActivity : BaseActivity() {

    private val viewModel: SubscriptionViewModel by viewModels()

    var service: ILoginCheckService? = null
    var connection: LoginCheckServiceConnection? = null
    var isLoggedIn: Boolean? = null

    var listIsLoadedInMyket: Boolean = false


    companion object {
        private const val EXTRA_REDIRECT_URL = "redirect_url_extra"
        private const val EXTRA_SELECTED_ID = "selected_id_extra"
        private const val ENTITY_ID = "entityId"
        const val PLAYSTORE_VERSION = "playstore"
        const val BAZAAR_VERSION = "bazaar"
        const val MYKET_VERSION = "myket"

        const val isIranianMarket =
            BuildConfig.FLAVOR == BAZAAR_VERSION || BuildConfig.FLAVOR == MYKET_VERSION

        private const val MARKET_IS_NOT_INSTALLED_CODE = "3"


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

        btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    fun setActionButtonText(title: String) {
//        btnSubscriptionAction.text = title
    }

    private fun initObserver() {

        viewModel.subscriptionPlans.observe(this) {
            if (!viewModel.needObservePlans) {
                if (BuildConfig.FLAVOR == BAZAAR_VERSION)
                    initService()
                if (BuildConfig.FLAVOR == MYKET_VERSION) {
                    viewModel.checkMarketPurchase(this@SubscriptionActivity)
                    listIsLoadedInMyket = true
                }
            }
        }

        viewModel.getCheckMarketPurchaseState().observe(this) { marketState ->
            ir.kidzy.logger.Logger.d("marketState is :  ${marketState?.name}")
            when (marketState) {
                MarketPurchaseState.CONSUMED -> {
                    Toaster.message(
                        this,
                        messageRes = R.string.subscription_plan_activated,
                        Toast.LENGTH_LONG,
                        false
                    )
                    finish()
                }

                MarketPurchaseState.FAILED_CONSUMED -> {
                    if (viewModel.currentState.value == SubscriptionViewModel.SubscriptionState.SELECT_PLAN) {
                        Toaster.message(
                            this,
                            messageRes = R.string.subscription_purchase_not_successful
                        )
                        finish()
                    } else {
                        //show try again Dialog
                        DialogManager.showTryAgainDialog(
                            this,
                            getString(R.string.subscription_purchase_not_successful),
                            onTry = {
                                viewModel.checkMarketPurchase(this)
                            }, onNegative = {
                                finish()
                            })
                    }

                }

                MarketPurchaseState.VALIDATION_FAILED -> {
                    //show try again Dialog
                    DialogManager.showTryAgainDialog(
                        this,
                        getString(R.string.subscription_purchase_not_successful),
                        onTry = {
                            viewModel.checkTryAgainForValidation(this)
                        }, onNegative = {
                            finish()
                        })
                }

                MarketPurchaseState.LOADING -> {
                    if (!viewModel.isLoading()) {
                        viewModel.startLoading()
                    }
                }

                MarketPurchaseState.NOT_LOADING -> {
                    viewModel.loadSubscriptionsPlans(true)
                }

            }
        }

        viewModel.getMarketPurchaseToken().observe(this) {
            it?.let { token ->
                if (token.isNotEmpty()) {
                    viewModel.getMarketSelectedModel()
                    viewModel.handleMarketPurchaseVerification(this, it)
                }
            }
        }

        viewModel.getPurchaseErrorMassage().observe(this) {
            it?.let {
                if (it == MARKET_IS_NOT_INSTALLED_CODE)
                    DialogManager.showInformationDialog(
                        this,
                        message = getString(R.string.must_install_market),
                        onPositive = { finish() })
                else
                    Toaster.message(this, it)
            }
        }

        viewModel.currentState.observe(this) { state ->
            when (state) {
                SubscriptionViewModel.SubscriptionState.PREMIUM_SERVICES -> showPremiumServiceFragment()
                SubscriptionViewModel.SubscriptionState.SELECT_PLAN -> {
                    viewModel.resetVoucherParameters()
                    showSelectPlanFragment()
                    viewModel.getCheckMarketPurchaseState()
                    loadSubscriptions()
                }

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
                        activityResultRegistry,
                        viewModel.getSelectedPlan()?.voucher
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

    private fun showPremiumServiceFragment() {
        showFragment(SubscriptionPremiumServicesFragment())
    }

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
            viewModel.isPremiumServicesState() -> {
                finish()
            }

            else -> {
                viewModel.backToTheLastState()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (BuildConfig.FLAVOR == BAZAAR_VERSION)
            if (BazaarClientProxy.isBazaarInstalledOnDevice(this)) {
                if (viewModel.currentState.value == SubscriptionViewModel.SubscriptionState.SELECT_PLAN)
                    initService()
            } else {
                showMustInstallBazaarDialog()
            }

    }

    private fun loadSubscriptions() {
        if (viewModel.currentState.value == SubscriptionViewModel.SubscriptionState.SELECT_PLAN) {
            if (BuildConfig.FLAVOR == BAZAAR_VERSION) {
                viewModel.loadSubscriptionsPlans(false)
            } else if (BuildConfig.FLAVOR == MYKET_VERSION) {
                if (!listIsLoadedInMyket)
                    viewModel.loadSubscriptionsPlans(false)
            } else {
                viewModel.loadSubscriptionsPlans(true)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        releaseService()
    }

    override fun onDestroy() {
        super.onDestroy()

        viewModel.resetVoucherPref()
    }

    private fun initService() {

        if (connection == null) {
            connection = LoginCheckServiceConnection()

            val intent = Intent(
                "com.farsitel.bazaar.service.LoginCheckService.BIND"
            )
            intent.setPackage("com.farsitel.bazaar")
            bindService(intent, connection!!, BIND_AUTO_CREATE)
        } else {
            checkBazaarLoginState()
        }
    }

    private fun releaseService() {
        connection?.let {
            unbindService(it)
        }
        connection = null
    }

    inner class LoginCheckServiceConnection : ServiceConnection {
        override fun onServiceConnected(componentName: ComponentName, iBinder: IBinder) {
            service = ILoginCheckService.Stub
                .asInterface(iBinder as IBinder?)
            try {
                isLoggedIn = service?.isLoggedIn
                Log.d("javad", " onService  Connected")
                Log.d("javad", "result is :    $isLoggedIn")
                checkBazaarLoginState()
            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("javad", " Exception  ${e.message}")
            }
        }

        override fun onServiceDisconnected(componentName: ComponentName) {
            Log.d("javad", "onService  Disconnected")

            service = null
        }
    }

    private fun openBazaarLoginPage() {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse("bazaar://login")
        intent.setPackage("com.farsitel.bazaar")
        startActivity(intent)
    }

    private fun checkBazaarLoginState() {
        isLoggedIn?.let {
            if (it)
                viewModel.checkMarketPurchase(this@SubscriptionActivity)
            else
                showLoginToBazaarLogin()
        }
    }

    private fun showLoginToBazaarLogin() {
        DialogManager.showConfirmationDialog(
            this,
            getString(R.string.subscription_must_login_to_bazaar),
            {
                openBazaarLoginPage()
            },
            {
                finish()
            })
    }

    private fun showMustInstallBazaarDialog() {
        DialogManager.showConfirmationDialog(
            this,
            getString(R.string.subscription_must_install_bazaar_application),
            {
                goToBazaarInstallationPage()
            },
            {

            })
    }

    private fun goToBazaarInstallationPage() {
        val url = "https://cafebazaar.ir/install"
        this.openUrlInBrowser(url)
    }


}
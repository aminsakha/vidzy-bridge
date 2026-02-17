package ir.vidzy.app.view.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import com.farsitel.bazaar.BazaarClientProxy
import com.farsitel.bazaar.ILoginCheckService
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySubscriptionBinding
import ir.vidzy.app.model.SubscriptionUiModel
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.isBazaarVersion
import ir.vidzy.app.util.extension.isDirectVersion
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.relativeDateSubscription
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.PaymentFailedFragment
import ir.vidzy.app.view.fragment.PaymentSuccessFragment
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SubscriptionViewModel


@AndroidEntryPoint
class SubscriptionActivity : BaseActivity() {

    private val viewModel: SubscriptionViewModel by viewModels()

    var service: ILoginCheckService? = null
    var connection: LoginCheckServiceConnection? = null
    var isLoggedIn: Boolean? = null

    var listIsLoadedInMyket: Boolean = false

    private lateinit var binding: ActivitySubscriptionBinding

    val isTelevisionVersion = BuildConfig.FLAVOR == TV_VERSION


    companion object {
        private const val EXTRA_REDIRECT_URL = "redirect_url_extra"
        private const val EXTRA_SELECTED_ID = "selected_id_extra"
        private const val PAYMENT_SUCCESS_EXTRA = "payment_success_extra"
        private const val PAYMENT_DATA_EXTRA = "payment_data_extra"
        private const val PAYMENT_FAILED_EXTRA = "payment_failed_extra"
        private const val ENTITY_ID = "entityId"
        const val PLAYSTORE_VERSION = "playstore"
        const val BAZAAR_VERSION = "bazaar"
        const val MYKET_VERSION = "myket"
        const val TV_VERSION = "tv"

        val isIranianMarket: Boolean
            get() = BuildConfig.FLAVOR == BAZAAR_VERSION || BuildConfig.FLAVOR == MYKET_VERSION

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

        fun showPaymentSuccess(context: Context, plan: SubscriptionUiModel) {
            context.startActivity(
                Intent(context, SubscriptionActivity::class.java).apply {
                    putExtra(PAYMENT_SUCCESS_EXTRA, true)
                    putExtra(PAYMENT_DATA_EXTRA, plan)
                }
            )
        }

        fun showPaymentFailed(context: Context) {
            context.startActivity(
                Intent(context, SubscriptionActivity::class.java).apply {
                    putExtra(PAYMENT_FAILED_EXTRA, true)
                }
            )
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

            if (containsKey(PAYMENT_SUCCESS_EXTRA)) {
                viewModel.setPayment(true)
                viewModel.showPaymentSuccess()

                if (isDirectVersion)
                    viewModel.setSelectedPlan(getParcelable(PAYMENT_DATA_EXTRA))
                else
                    viewModel.getMarketSelectedModel()
            }


            if (containsKey(PAYMENT_FAILED_EXTRA)) {
                viewModel.setPayment(true)
                viewModel.showPaymentFailed()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        initView()
        handleIntentData()
        initObserver()
    }

    override fun onPause() {
        super.onPause()
        releaseService()
    }

    override fun onDestroy() {
        super.onDestroy()

        viewModel.resetVoucherPref()
    }

    /**
     * init views
     */
    private fun initView() {

        if (viewModel.hasSubscription()) {
            DialogManager.showHasSubDialog(this, onDismissClicked = {
                finish()
            })
            viewModel.getLastActiveSubscriptionOfUserRemainedTime()
        }


        binding.btnBack.setVidzyClickListener {
            onBackPressed()
        }

        binding.btnDeleteVoucher.setVidzyClickListener {
            binding.edtVoucher.text.clear()
            viewModel.setVoucherFlag(false)
            viewModel.subscriptionPlans.value = viewModel.subscriptionPlans.value
        }

        viewModel.subscriptionTimeEnds.observe(this) {
            if (viewModel.hasSubscription()) {
                changeSubscriptionStatus(it)
            } else {
                binding.subTitle.text =
                    getString(
                        R.string.activity_subscription_sub_title,
                        viewModel.getAllowedWatchTimeFilm()
                    )
            }
        }

        binding.edtVoucher.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                viewModel.setVoucherFlag(false)
            }

        })

        binding.btnSetVoucher.setVidzyClickListener {
            if (BuildConfig.FLAVOR == MYKET_VERSION)
                Toaster.message(
                    this,
                    messageRes = R.string.subscription_do_not_use_myket_market,
                    Toast.LENGTH_LONG,
                    false
                )
            else
                viewModel.checkVoucher(binding.edtVoucher.text.toString())
        }

        binding.btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun initObserver() {

        viewModel.voucherIsSet.observe(this) { pricesChanged ->
            changeVoucherButtonsState(pricesChanged)
        }


        viewModel.subscriptionPlansAfterVoucher.observe(this) { plans ->
            if (plans?.isNotEmpty() == true)
                initSubscriptionList(plans.toMutableList())
        }

        viewModel.subscriptionPlans.observe(this) { plans ->
            if (plans?.isNotEmpty() == true) {
                initSubscriptionList(plans.toMutableList())
                changeVoucherButtonsState(false)
                initMarketFlowBasedOnSubscriptionPlans()
            }

        }

        viewModel.currentState.observe(this) { state ->
            binding.subscriptionContainer.show()
            when (state) {
                SubscriptionViewModel.PaymentState.PAYMENT_SUCCESS -> showPaymentSuccessFragment()
                SubscriptionViewModel.PaymentState.PAYMENT_FAILED -> showPaymentFailedFragment()
            }
        }

        viewModel.getCheckMarketPurchaseState().observe(this) { marketState ->
            ir.kidzy.logger.Logger.d("marketState is :  ${marketState?.name}")
            when (marketState) {
                MarketPurchaseState.CONSUMED -> {
                    viewModel.showPaymentSuccess()
                }

                MarketPurchaseState.FAILED_CONSUMED -> {
                    //show try again Dialog
                    viewModel.showPaymentFailed()
                }

                MarketPurchaseState.VALIDATION_FAILED -> {
                    //show try again Dialog
                    viewModel.showPaymentFailed()
                }

                MarketPurchaseState.LOADING -> {
                    if (!viewModel.isLoading()) {
                        viewModel.startLoading()
                    }
                }

                MarketPurchaseState.NOT_LOADING -> {
                    viewModel.stopLoading()
                }

                else -> {}
            }
        }

        viewModel.getMarketPurchaseToken().observe(this) {
            handleMarketPurchaseToken(it)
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
                showLoginActivity(true)
            }
        }

        viewModel.paymentUrl.observe(this) { url ->
            handleNextStepBasedOnPaymentUrl(url)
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

    private fun handleMarketPurchaseToken(token: String?) {
        val token = token ?: return
        if (token.isEmpty()) return

        viewModel.getMarketSelectedModel()
        viewModel.handleMarketPurchaseVerification(this, token)

    }

    private fun initSubscriptionList(items: MutableList<SubscriptionUiModel>) = with(binding) {
        val rowCount = if (isLandscapeDevice()) 3 else 1
        subscriptionsList.layoutManager =
            RtlGridLayoutManager(this@SubscriptionActivity, rowCount)
        subscriptionsList.itemAnimator = null
        val adapter = SubscriptionsAdapter(
            items,
            viewModel.initialSelectedSubscription,
            onItemSelected = { plan ->
                clickOnSubscriptionItem(plan)

            }, onItemSelectedBackground = {
                viewModel.selectedBackgroundColor = it
            })
        subscriptionsList.adapter = adapter
        subscriptionsLoading.gone()
    }

    private fun clickOnSubscriptionItem(plan: SubscriptionUiModel) {
        if (!viewModel.isUserLogIn()) {
            showLoginActivity(
                showToast = true,
                activity = this@SubscriptionActivity,
                finishLastActivity = true
            )
            return
        }

        viewModel.apply {
            viewModel.sendClickOnSubscriptionPlan(plan.name)
            setSelectedPlan(plan)
            showSetVoucherState(
                getProductId(),
                this@SubscriptionActivity,
                activityResultRegistry
            )
        }

        showInvoiceDialog(plan)
    }

    private fun changeVoucherButtonsState(isSet: Boolean) {
        if (!viewModel.isPayment)
            if (isSet) {
                binding.btnSetVoucher.gone()
                binding.btnDeleteVoucher.show()
            } else {
                binding.btnDeleteVoucher.gone()
                binding.btnSetVoucher.show()
            }
    }

    private fun changeSubscriptionStatus(timeEnd: Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            binding.title.text =
                getString(R.string.subscription_premium_service_has_subscription_title)

            binding.subTitle.text = timeLeft(
                (timeEnd - System.currentTimeMillis()) / 1000
            )
        } else {
            binding.subTitle.text = getString(R.string.profile_you_have_subscription)
        }
    }

    private fun timeLeft(secondsLeft: Long): String =
        getString(
            R.string.subscription_time_left, this.relativeDateSubscription(secondsLeft)
        )

    private fun handleNextStepBasedOnPaymentUrl(url: String?) {
        if (url == null) return

        // TV version
        if (isTelevisionVersion) {
            handleTelevisionPayment(url)
            return
        }

        // Bazaar version
        if (isBazaarVersion) {
            viewModel.payThePrice(
                true,
                "",
                this,
                activityResultRegistry
            )
            return
        }

        openUrlInBrowser(url)
        finish()

    }

    private fun handleTelevisionPayment(url: String) {
        val plan = viewModel.getSelectedPlan() ?: return

        if (plan.price > 0) {
            DialogManager.showPaymentLinkQrCodeDialog(this, url, plan)
        } else {
            viewModel.showPaymentSuccess()
        }
    }

    private fun initMarketFlowBasedOnSubscriptionPlans() {
        when (BuildConfig.FLAVOR) {
            BAZAAR_VERSION -> handleBazaarFlow()
            MYKET_VERSION -> handleMyketFlow()
        }
    }

    private fun handleBazaarFlow() {
        if (BazaarClientProxy.isBazaarInstalledOnDevice(this)) {
            initService()
        } else {
            showMustInstallBazaarDialog()
        }
    }

    private fun handleMyketFlow() {
        viewModel.checkMarketPurchase(this@SubscriptionActivity)
        listIsLoadedInMyket = true
    }


    /**
     * payment service
     */
    private fun initService() {

        if (connection == null) {
            connection = LoginCheckServiceConnection()

            val intent = Intent(
                "com.farsitel.bazaar.service.LoginCheckService.BIND"
            )
            intent.setPackage("com.farsitel.bazaar")
            bindService(intent, connection!!, BIND_AUTO_CREATE)
            return
        }

        checkBazaarLoginState()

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

    /**
     * dialog and activities
     */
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
            onPositive = {
                openBazaarLoginPage()
            },
            onNegative = {
                finish()
            })
    }

    private fun showMustInstallBazaarDialog() {
        DialogManager.showConfirmationDialog(
            this,
            getString(R.string.subscription_must_install_bazaar_application),
            onPositive = {
                goToBazaarInstallationPage()
            },
            onNegative = {

            })
    }

    private fun goToBazaarInstallationPage() {
        val url = "https://cafebazaar.ir/install"
        this.openUrlInBrowser(url)
    }

    private fun showInvoiceDialog(plan: SubscriptionUiModel) {
        DialogManager.showInvoiceDialog(
            this@SubscriptionActivity, plan,
            onActionClick = {
                viewModel.payThePrice(
                    false,
                    "",
                    this@SubscriptionActivity,
                    activityResultRegistry
                )
            }, onCloseClick = {})
    }

    private fun showPaymentSuccessFragment() = with(binding) {
        hideScreenGroup.gone()
        showFragment(
            PaymentSuccessFragment().setValue(
                planData = viewModel.getSelectedPlan(),
                onBackClick = {
                    finish()
                }
            )
        )
    }

    private fun showPaymentFailedFragment() = with(binding) {
        hideScreenGroup.gone()
        showFragment(
            PaymentFailedFragment().setValue(
                onBackClick = {
                    finish()
                },
                onRetryClick = {
                    subscriptionContainer.gone()
                    hideScreenGroup.show()
                    viewModel.apply {
                        if (getCheckMarketPurchaseState().value == MarketPurchaseState.FAILED_CONSUMED)
                            checkMarketPurchase(this@SubscriptionActivity)
                        else
                            checkTryAgainForValidation(this@SubscriptionActivity)
                    }
                }
            )
        )
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.subscriptionContainer, false)
    }

}

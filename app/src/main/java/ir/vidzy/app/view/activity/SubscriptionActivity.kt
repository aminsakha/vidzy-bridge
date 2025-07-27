package ir.vidzy.app.view.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.renderscript.Allocation
import androidx.renderscript.Element
import androidx.renderscript.RenderScript
import androidx.renderscript.ScriptIntrinsicBlur
import com.farsitel.bazaar.BazaarClientProxy
import com.farsitel.bazaar.ILoginCheckService
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySubscriptionBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.isBazaarVersion
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.relativeDateSubscription
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.view.dialog.DialogManager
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
        private const val ENTITY_ID = "entityId"
        const val PLAYSTORE_VERSION = "playstore"
        const val BAZAAR_VERSION = "bazaar"
        const val MYKET_VERSION = "myket"
        const val TV_VERSION = "tv"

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
        binding = ActivitySubscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        handleIntentData()
        initObserver()
    }

    private val BITMAP_SCALE = 0.4f
    private val BLUR_RADIUS = 7.5f

    fun blur(context: Context?, image: Bitmap): Bitmap? {
        val width = Math.round(image.width * BITMAP_SCALE).toInt()
        val height = Math.round(image.height * BITMAP_SCALE).toInt()
        val inputBitmap = Bitmap.createScaledBitmap(image, width, height, false)
        val outputBitmap = Bitmap.createBitmap(inputBitmap)
        val rs = RenderScript.create(context)
        val theIntrinsic = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
        val tmpIn = Allocation.createFromBitmap(rs, inputBitmap)
        val tmpOut = Allocation.createFromBitmap(rs, outputBitmap)
        theIntrinsic.setRadius(BLUR_RADIUS)
        theIntrinsic.setInput(tmpIn)
        theIntrinsic.forEach(tmpOut)
        tmpOut.copyTo(outputBitmap)
        return outputBitmap
    }


    private fun initSubscriptionList(items: MutableList<SubscriptionModel>) = with(binding) {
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
        binding.subscriptionsList.adapter = adapter
        subscriptionsLoading.gone()
    }

    private fun clickOnSubscriptionItem(plan: SubscriptionModel) {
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

    private fun showInvoiceDialog(plan: SubscriptionModel) {
        DialogManager.showInvoiceDialog(
            this@SubscriptionActivity, plan,
            onActionClick = {
                viewModel.payThePrice(
                    false,
                    "",
                    this@SubscriptionActivity,
                    activityResultRegistry,
                    viewModel.getSelectedPlan()?.voucher
                )
            }, onCloseClick = {})
    }

    private fun changeVoucherButtonsState(isSet: Boolean) {
        if (isSet) {
            binding.btnSetVoucher.gone()
            binding.btnDeleteVoucher.show()
        } else {
            binding.btnDeleteVoucher.gone()
            binding.btnSetVoucher.show()
        }
    }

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
                    "در غیر این صورت می تونی روزانه به صورت رایگان   ${viewModel.getAllowedWatchTimeFilm()} دقیقه کارتون ببینی"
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

    fun setActionButtonText(title: String) {
//        btnSubscriptionAction.text = title
    }

    private fun initObserver() {

        viewModel.voucherIsSet.observe(this) { pricesChanged ->
            changeVoucherButtonsState(pricesChanged)
        }


        viewModel.subscriptionPlansAfterVoucher.observe(this) { plans ->
            if (plans.isNotEmpty())
                initSubscriptionList(plans.toMutableList())
        }

        viewModel.subscriptionPlans.observe(this) { plans ->
            if (plans.isNotEmpty()) {
//                    binding.voucherParent.show()
                initSubscriptionList(plans.toMutableList())
                changeVoucherButtonsState(false)

                if (BuildConfig.FLAVOR == BAZAAR_VERSION)
                    if (BazaarClientProxy.isBazaarInstalledOnDevice(this)) {
                        initService()
                    } else {
                        showMustInstallBazaarDialog()
                    }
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
                    viewModel.stopLoading()
                }

                else -> {}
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
                    if (!isTelevisionVersion) {
                        openUrlInBrowser(url)
                        finish()
                    } else {
                        viewModel.getSelectedPlan()?.let { plan ->
                            viewModel.stopLoading()
                            if (plan.price > 0)
                                DialogManager.showPaymentLinkQrCodeDialog(
                                    this,
                                    url,
                                    plan
                                )
                            else {
                                Toaster.message(
                                    this,
                                    R.string.subscription_plan_activated,
                                    Toast.LENGTH_LONG
                                )
                                finish()
                            }
                        }
                    }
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


    override fun onResume() {
        super.onResume()

        /*        if (BuildConfig.FLAVOR == BAZAAR_VERSION)
                    if (BazaarClientProxy.isBazaarInstalledOnDevice(this)) {
                        initService()
                    } else {
                        showMustInstallBazaarDialog()
                    }*/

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
package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.widget.Toast
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.HomeModel
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.HomeVideosAdapter
import ir.vidzy.app.databinding.ActivityMainBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.handleDeepLink
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.openAppPageInMarket
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.HomeFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.Exception


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    // Deep Link Actions
    companion object {
        const val ACTION_BUY_SUBSCRIPTION = "subscription"
        private const val ACTION_OPEN_FILM = "films"
        private const val ACTION_OPEN_SEASON = "episodes"
        private const val ACTION_OPEN_SERIAL = "seasons"
        private const val ACTION_EDIT_PROFILE = "profile"
        private const val ACTION_OPEN_SUBSCRIPTION = "users/subscription"

        private const val REDIRECT_URL_KEY = "redirectUrl"

        private const val TOAST_DELAY_TIME: Long = 1000
        private const val DEEPLINK_DOMAIN = "kidzy.land"

        const val PAGE_STATE_KEY = "page_state_key"


        fun showDownloadPage(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            intent.putExtra(PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
            context.startActivity(intent)
        }

        fun showProfilePage(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            intent.putExtra(PAGE_STATE_KEY, MainViewModel.MainPageState.PROFILE)
            context.startActivity(intent)
        }

    }

    private val viewModel: MainViewModel by viewModels()
    private val subscriptionViewModel: SubscriptionViewModel by viewModels()
    lateinit var binding: ActivityMainBinding


    private var backedOnce = false
    private var allowToShowPromotionDialog = true

    private val isMarketType = BuildConfig.FLAVOR == "bazaar" || BuildConfig.FLAVOR == "myket"


    val homeIconViewList: MutableList<View> = arrayListOf()
    val homeIconBackgroundViewList: MutableList<View> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntentData(intent)
        initView()
        initObservers()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }

    private fun initView() {

        homeIconViewList.add(0, binding.btnShowProfile)
        homeIconBackgroundViewList.add(0, binding.profileSelectedBackground)
        homeIconViewList.add(1, binding.btnShowHome)
        homeIconBackgroundViewList.add(1, binding.homeSelectedBackground)
        homeIconViewList.add(2, binding.btnShowDownloads)
        homeIconBackgroundViewList.add(2, binding.downloadsSelectedBackground)

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        viewModel.checkProgressiveDownloaderFiles(this)

        binding.btnShowProfile.setTvFocusableChange()

        /*        // searchBox
                btnShowSearchBox.setTvFocusableChange()
                btnShowSearchBox.setVidzyClickListener {
                    viewModel.sendClickOnSearchIconHomePage()
                    SearchActivity.showSearch(this)
                }*/

        // collection
        /*        btnShowCollection.setTvFocusableChange()
                btnShowCollection.setVidzyClickListener {
                    viewModel.sendClickOnCollectionIconHomePage()
                    showCollectionActivity()
                }*/

        //film products
        /*        btnShowFilms.setTvFocusableChange()
                btnShowFilms.setVidzyClickListener {
                    viewModel.sendClickOnFilmIconHomePage()
                    FilmsActivity.showMoviesActivity(this)
                }*/

        //downloads
        binding.btnShowDownloads.setTvFocusableChange()
        binding.btnShowDownloads.setVidzyClickListener {
            viewModel.clickOnDownloadIconHomePage()
            if (!viewModel.isDownloadsPageState())
                viewModel.setMainPageState(MainViewModel.MainPageState.DOWNLOAD)
        }

        binding.btnShowProfile.setVidzyClickListener {
            if (!viewModel.isProfilePageState())
                viewModel.setMainPageState(MainViewModel.MainPageState.PROFILE)
        }

        binding.btnShowHome.setVidzyClickListener {
            if (!viewModel.isHomePageState())
                viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
        }

        //home lists
        initHomeList()

        // check subscription
        subscriptionViewModel.loadSubscriptionsPlans(false)

    }

    private fun showCollectionActivity() {
        startActivity(Intent(this, CollectionActivity::class.java))
    }

    private fun initHomeList() {


    }

    /**
     * Observers
     */

    private fun initObservers() {

        // subscription
        subscriptionViewModel.subscriptionPlans.observe(this) {
            if (isMarketType && it.isNotEmpty()) {
                subscriptionViewModel.checkMarketPurchase(this)
            }
        }

        subscriptionViewModel.getMarketPurchaseToken().observe(this) {
            it?.let { token ->
                if (token.isNotEmpty()) {
                    subscriptionViewModel.getMarketSelectedModel()
                    subscriptionViewModel.handleMarketPurchaseVerification(this, it)
                }
            }
        }

        subscriptionViewModel.getCheckMarketPurchaseState().observe(this) { marketState ->
            Logger.d("marketState is :  ${marketState?.name}")
            when (marketState) {
                MarketPurchaseState.CONSUMED -> {
                    Toaster.message(
                        this,
                        messageRes = R.string.subscription_plan_activated,
                        Toast.LENGTH_LONG,
                        false
                    )
                }
            }
        }

        viewModel.mainPageState.observe(this) { mainPageState ->
            when (mainPageState) {
                MainViewModel.MainPageState.HOME -> {
                    animateSelectedNavIcon(binding.btnShowHome)
                    showFragment(HomeFragment())
                }

                MainViewModel.MainPageState.PROFILE -> {
                    animateSelectedNavIcon(binding.btnShowProfile)
                    showFragment(ProfileFragment())
                }

                MainViewModel.MainPageState.DOWNLOAD -> {
                    animateSelectedNavIcon(binding.btnShowDownloads)
                    showFragment(DownloadVideoFragment())
                }
            }

        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.vpnIsConnected.observe(this) { vpnIsConnected ->
            if (vpnIsConnected)
                DialogManager.showVpnDialog(this)
        }

        viewModel.userUsageSubscriptionStatus.observe(this) {
            if (it.isCandidForPurchase)
                showEndSubscriptionDialog()
        }


        /*        viewModel.hasPremiumService.observe(this) {
                    if (it)
                        btnShowPremium.gone()
                    else
                        btnShowPremium.show()
                }*/

        viewModel.getInternetConnection().observe(this) {
            if (it)
                DialogManager.showOfflineDialog(
                    this,
                    onDownloadsAction = {
                        viewModel.setMainPageState(MainViewModel.MainPageState.DOWNLOAD)
                    },
                    onTryAgainAction = {
                        viewModel.loadHomeData()
                    })
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.errorEvent.observe(this) { error ->
            error.showToast(this)
        }

        viewModel.loading.observe(this) { loading ->
            if (loading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        viewModel.profileUpdated.observe(this) { user ->
            binding.btnShowProfile.layoutParams.width = binding.btnShowHome.width
            binding.btnShowProfile.layoutParams.height = binding.btnShowHome.height
            binding.btnShowProfile.loadAvatar(user.avatar)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            Handler(Looper.getMainLooper()).postDelayed({
                messageEvent.showToast(this)
            }, TOAST_DELAY_TIME)
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
/*            if (notLoggedIn) {
//                setDefaultIconToAvatar()
                btnShowProfile.setVidzyClickListener {
                    showLoginActivity(true)
                }
            } else {
                btnShowProfile.setVidzyClickListener {
                    ProfileActivity.showProfile(this)
                }
            }*/
        }

        // show update app dialog
        viewModel.updateReady.observe(this) { updateModel ->
            DialogManager.showUpdateAppDialog(
                this,
                updateModel.title,
                updateModel.description,
                updateModel.newFeatures,
                onPositive = {
                    viewModel.sendClickOnYesUpdateDialog()
                    openAppPageInMarket(
                        directLink = updateModel.link,
                        podBoxLink = updateModel.podBoxLink
                    )
                },
                onDismiss = {
                    viewModel.sendClickOnNoUpdateDialog()
                    if (updateModel.isForceUpdate)
                        finish()
                }
            )
        }

        viewModel.dataCleared.observe(this) { restart ->
            if (restart)
                resetApp()
        }

        // show promotion dialog
        viewModel.promotionReady.observe(this) { promotionModel ->
            if (allowToShowPromotionDialog) {
                DialogManager.showPromotionDialog(this, promotionModel, onOpenLink = { link ->
                    if (!link.isNullOrEmpty()) {
                        if (link.contains(DEEPLINK_DOMAIN)) {
                            handleDeepLink(
                                link,
                                Uri.parse(link),
                                onBuyingSubscription = {
                                    viewModel.extractionDataFromPaymentUri(
                                        Uri.parse(link)
                                    )
                                })
                        } else {
                            openUrlInBrowser(link)
                        }
                    }
                    viewModel.sendBannerClickedEvent()
                }, onDismiss = {
                    // do nothing
                    viewModel.resumeBackgroundMusicState()
                })
            }

        }

    }

    private fun showEndSubscriptionDialog() {
        DialogManager.showEndOrReservationDialog(
            this,
            getString(R.string.dialog_buy_subscription_description),
            getString(R.string.dialog_buy_subscription_tittle), onAction = {
                SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
            }, onClose = {

            }
        )
    }

    private fun handleIntentData(intent: Intent?) {

        intent?.extras?.let {
            if (it.containsKey(PAGE_STATE_KEY)) {
                when (it.get(PAGE_STATE_KEY)) {
                    MainViewModel.MainPageState.DOWNLOAD -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.DOWNLOAD)
                    }

                    MainViewModel.MainPageState.PROFILE -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.DOWNLOAD)
                    }

                    else -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                    }
                }
            }
        }


        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this, onBuyingSubscription = {
                viewModel.extractionDataFromPaymentUri(it)
            })
        }
    }

    private fun showFragment(fragment: BaseFragment) {
        removeSystemUi(window)
        showFragment(fragment, R.id.homeContentFrame, false)
    }

    private fun animateSelectedNavIcon(selectedView: View) {

        var selectedViewPosition = 0

        homeIconViewList.forEachIndexed { index, view ->
            if (view.id != selectedView.id) {
                view.scaleX = 1f
                view.scaleY = 1f
                homeIconBackgroundViewList[index].gone()
            } else {
                view.scaleX = 1.1f
                view.scaleY = 1.1f
                selectedViewPosition = index
            }
        }

        try {
            YoYo.with(Techniques.ZoomIn).duration(400).playOn(selectedView)
            homeIconBackgroundViewList[selectedViewPosition].show()
            YoYo.with(Techniques.ZoomIn).duration(400)
                .playOn(homeIconBackgroundViewList[selectedViewPosition])
            //todo , yoyo for background
        } catch (e: Exception) {
            Logger.d("${e.message}")
        }


    }


    override fun onResume() {
        super.onResume()

        Logger.d("javad", "onResume")

        allowToShowPromotionDialog = true
        viewModel.initializeBackgroundMusicState(this)
        viewModel.getProfile()
        viewModel.loadHomeData()
        viewModel.checkForUpdate(this)
        viewModel.checkFirstTimeGettingPatentSetting()
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onStop() {
        super.onStop()
        allowToShowPromotionDialog = false
    }

    override fun onPause() {
        super.onPause()
        allowToShowPromotionDialog = false
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopMainInto()
        allowToShowPromotionDialog = false
    }

    override fun onBackPressed() {

        if (!backedOnce) {
            Toaster.exitMessage(this@MainActivity)
            backedOnce = true
            lifecycleScope.launch {
                delay(3000)
                backedOnce = false
            }
        } else {
            finish()
        }


    }

    private fun setDefaultIconToAvatar() {
//        userAvatar.setIcon(R.mipmap.ic_default_avatar)
    }

    override fun onSaveInstanceState(outState: Bundle, outPersistentState: PersistableBundle) {
//        super.onSaveInstanceState(outState, outPersistentState)
    }


}
package ir.vidzy.app.view.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.setPadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityMainBinding
import ir.vidzy.app.model.PromotionUiModel
import ir.vidzy.app.model.RemoteConfigInfoUiModel
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.DeveloperToolsNotifier
import ir.vidzy.app.util.deeplink.handleDeepLink
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.openAppPageInMarket
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.switchFragment
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.ChallengeFragment
import ir.vidzy.app.view.fragment.HomeFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : BaseActivity() {

    // Deep Link Actions
    companion object {
        const val ACTION_BUY_SUBSCRIPTION = "subscription"
        private const val TOAST_DELAY_TIME: Long = 1000
        const val PAGE_STATE_KEY = "page_state_key"
        const val IS_FROM_SPLASH_SCREEN = "isFromSplashScreen"

        // FIXME
        private const val PROMOTION_DIALOG_TAG = "PromotionDialogFragment"

        fun showDownloadPage(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            intent.putExtra(PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
            context.startActivity(intent)
        }

        fun createDownloadPageIntent(context: Context): Intent {
            return Intent(context, MainActivity::class.java).apply {
                putExtra(PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
            }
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

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (BuildConfig.DEBUG && isGranted) {
                DeveloperToolsNotifier.show(this)
            }
        }

    private val isMarketType = BuildConfig.FLAVOR == "bazaar" || BuildConfig.FLAVOR == "myket"
    private var lastShownPromotionId: String? = null

    val homeIconViewList: MutableList<View> = arrayListOf()
    val homeIconBackgroundViewList: MutableList<View> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        // Handle intent only if not restoring
        if (savedInstanceState == null) {
            handleIntentData(intent)
        }

        initView()
        initObservers()

        if (BuildConfig.DEBUG) {
            maybeShowDeveloperToolsNotification()
        }

        onBackPressedDispatcher.addCallback(this) { onMainBackPressed() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }

    private fun handleIntentData(intent: Intent?) {

        intent?.extras?.let {
            if (it.containsKey(PAGE_STATE_KEY)) {
                when (it.get(PAGE_STATE_KEY)) {
                    MainViewModel.MainPageState.DOWNLOAD -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.DOWNLOAD)
                    }

                    MainViewModel.MainPageState.PROFILE -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.PROFILE)
                    }

                    else -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                    }
                }
            }

            with(intent.getBooleanExtra(IS_FROM_SPLASH_SCREEN, false)) {
                if (this) viewModel.mustCheckAuthorizedChildren()
            }
        }

        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(
                link = this.toString(),
                dataUri = this,
                onBuyingSubscription = { viewModel.extractionDataFromPaymentUri(it) },
                onShowChallengeList = {
                    viewModel.setMainPageState(MainViewModel.MainPageState.CHALLENGE)
                },
            )
        }
    }

    override fun onResume() {
        super.onResume()

        viewModel.initializeBackgroundMusicState(this)
        viewModel.getProfile()
        viewModel.checkRemoteConfigAndPromotion(this)
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onDestroy() {
        viewModel.stopMainInto()
        super.onDestroy()
    }

    private fun maybeShowDeveloperToolsNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission =
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                DeveloperToolsNotifier.show(this)
            } else {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            DeveloperToolsNotifier.show(this)
        }
    }

    private fun onMainBackPressed() {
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

    /** init views */
    private fun initView() {

        homeIconViewList.add(0, binding.btnShowHome)
        homeIconBackgroundViewList.add(0, binding.homeSelectedBackground)
        homeIconViewList.add(1, binding.btnShowDownloads)
        homeIconBackgroundViewList.add(1, binding.downloadsSelectedBackground)
        homeIconViewList.add(2, binding.btnShowProfile)
        homeIconBackgroundViewList.add(2, binding.profileSelectedBackground)
        homeIconViewList.add(3, binding.btnShowChallenge)
        homeIconBackgroundViewList.add(3, binding.challengeSelectedBackground)

        initializeUsageTimerLocker(binding.usageTimerLockView.exitButton, onExitClick = {})

        // downloads
        listOf(binding.btnShowDownloads, binding.btnShowDownloadsTextView).forEach { view ->
            view.setVidzyClickListener {
                if (!viewModel.isDownloadsPageState()) {
                    viewModel.sendNavigationItemClick(AppAnalyticsEvents.NavigationItem.DOWNLOADS)
                    viewModel.setMainPageState(MainViewModel.MainPageState.DOWNLOAD)
                }
            }
        }

        // profile
        listOf(binding.btnShowProfile, binding.btnShowProfileTextView).forEach { view ->
            view.setVidzyClickListener {
                if (!viewModel.isProfilePageState()) {
                    viewModel.sendNavigationItemClick(AppAnalyticsEvents.NavigationItem.PROFILE)
                    viewModel.setMainPageState(MainViewModel.MainPageState.PROFILE)
                }
            }
        }

        // home
        listOf(binding.btnShowHome, binding.btnShowHomeTextView).forEach { view ->
            view.setVidzyClickListener {
                if (!viewModel.isHomePageState()) {
                    viewModel.sendNavigationItemClick(AppAnalyticsEvents.NavigationItem.HOME)
                    viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                }
            }
        }

        // challenge
        listOf(binding.btnShowChallenge, binding.btnShowChallengeTextView).forEach { viwe ->
            viwe.setVidzyClickListener {
                if (viewModel.challengeEnabled.value == false) {
                    showFeatureDisabledDialog()
                } else if (!viewModel.isChallengePageState()) {
                    viewModel.sendNavigationItemClick(AppAnalyticsEvents.NavigationItem.CHALLENGE)
                    viewModel.setMainPageState(MainViewModel.MainPageState.CHALLENGE)
                }
            }
        }
    }

    private fun initObservers() {

        // subscription
        subscriptionViewModel.subscriptionPlans.observe(this) {
            if (isMarketType && it.isNotEmpty()) {
                subscriptionViewModel.checkMarketPurchase(this)
            }
        }

        subscriptionViewModel.getMarketPurchaseToken().observe(this) {
            it?.let { token ->
                if (token.isNotEmpty() && viewModel.hasPremiumService.value == false) {
                    subscriptionViewModel.getMarketSelectedModel()
                    subscriptionViewModel.handleMarketPurchaseVerification(this, it)
                }
            }
        }

        subscriptionViewModel.getCheckMarketPurchaseState().observe(this) { marketState ->
            when (marketState) {
                MarketPurchaseState.CONSUMED -> {
                    Toaster.message(
                        this,
                        messageRes = R.string.subscription_plan_activated,
                        Toast.LENGTH_LONG,
                        false,
                    )
                }

                else -> {}
            }
        }

        viewModel.isPaymentSuccess.observe(this) { isSuccess ->
            if (isSuccess) SubscriptionActivity.showPaymentSuccess(this, viewModel.selectedPlane!!)
        }

        viewModel.isPaymentFailed.observe(this) { isFailed ->
            if (isFailed) SubscriptionActivity.showPaymentFailed(this)
        }

        viewModel.mainPageState.observe(this) { mainPageState ->
            when (mainPageState) {
                MainViewModel.MainPageState.HOME -> {
                    animateSelectedNavIcon(binding.btnShowHome)
                    showFragment(
                        HomeFragment().setValues(viewModel.zypodCollaborationSubscriptionActivated)
                    )
                }

                MainViewModel.MainPageState.PROFILE -> {
                    animateSelectedNavIcon(binding.btnShowProfile)
                    showFragment(ProfileFragment().setValues { viewModel.getProfile() })
                }

                MainViewModel.MainPageState.DOWNLOAD -> {
                    animateSelectedNavIcon(binding.btnShowDownloads)
                    showFragment(DownloadVideoFragment())
                }

                MainViewModel.MainPageState.CHALLENGE -> {
                    if (viewModel.challengeEnabled.value == false) {
                        viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                        showFeatureDisabledDialog()
                    } else {
                        animateSelectedNavIcon(binding.btnShowChallenge)
                        showFragment(ChallengeFragment())
                    }
                }
            }
        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.exitButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.vpnIsConnected.observe(this) { vpnIsConnected ->
            if (vpnIsConnected) DialogManager.showVpnDialog(this)
        }

        viewModel.userUsageSubscriptionStatus.observe(this) {
            if (it.isCandidForPurchase) showEndSubscriptionDialog()
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.needForceLogout.observe(this) { loggedOut ->
            if (loggedOut) {
                showMustLogOutDialog()
            }
        }

        viewModel.challengeEnabled.observe(this) { enabled ->
            setChallengeNavigationVisible(enabled)
            if (!enabled && viewModel.isChallengePageState()) {
                viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                showFeatureDisabledDialog()
            }
        }

        viewModel.errorEvent.observe(this) { error -> error.showToast(this) }

        viewModel.loading.observe(this) { loading ->
            if (loading) showLoadingDialog() else hideLoadingDialog()
        }

        viewModel.profileUpdated.observe(this) { user ->
            binding.btnShowProfile.setPadding(
                resources.getDimension(R.dimen.margin_padding_very_tiny).toInt()
            )
            binding.btnShowProfile.loadAvatar(user.avatar)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            lifecycleScope.launch {
                delay(TOAST_DELAY_TIME)
                messageEvent.showToast(this@MainActivity)
            }
        }

        // show update app dialog
        viewModel.updateReady.observe(this) { updateModel -> showUpdateAppDialog(updateModel) }

        viewModel.dataCleared.observe(this) { restart -> if (restart) resetApp() }

        // show promotion dialog
        viewModel.promotionReady.observe(this) { promotionModel ->
            if (!isLandscapeDevice() && shouldShowPromotionDialog(promotionModel))
                showPromotionDialog(promotionModel)
        }
    }

    /** dialogs */
    private fun showUpdateAppDialog(updateModel: RemoteConfigInfoUiModel) {
        DialogManager.showUpdateAppDialog(
            this,
            updateModel.title,
            updateModel.description,
            updateModel.newFeatures,
            onPositive = {
                openAppPageInMarket(
                    directLink = updateModel.link,
                    podBoxLink = updateModel.podBoxLink,
                )
            },
            onDismiss = { if (updateModel.isForceUpdate) finish() },
        )
    }

    private fun showPromotionDialog(promotionUiModel: PromotionUiModel) {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            DialogManager.showPromotionDialog(
                this,
                promotionUiModel,
                onOpenLink = { link -> clickOnPromotionAction(link) },
                onDismiss = {
                    // do nothing
                    viewModel.resumeBackgroundMusicState()
                },
                onEndPromotionBanner = {},
            )
        }
    }

    private fun shouldShowPromotionDialog(promotionModel: PromotionUiModel): Boolean {
        val isDuplicate = lastShownPromotionId == promotionModel.id
        val isDialogShowing =
            supportFragmentManager.findFragmentByTag(PROMOTION_DIALOG_TAG)?.isAdded == true

        return (!isDuplicate && !isDialogShowing).also { canShow ->
            if (canShow) lastShownPromotionId = promotionModel.id
        }
    }

    private fun clickOnPromotionAction(link: String?) {
        if (!link.isNullOrEmpty()) {
            handleDeepLink(
                link = link,
                dataUri = link.toUri(),
                onBuyingSubscription = { viewModel.extractionDataFromPaymentUri(it) },
                onShowChallengeList = {
                    viewModel.setMainPageState(MainViewModel.MainPageState.CHALLENGE)
                },
            )
        }
    }

    private fun showEndSubscriptionDialog() {
        DialogManager.showEndOrReservationDialog(
            this,
            getString(R.string.dialog_buy_subscription_description),
            getString(R.string.dialog_buy_subscription_tittle),
            onAction = {
                SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
            },
            onClose = {},
        )
    }

    private fun showMustLogOutDialog() {
        DialogManager.showMustLogOutDialog(
            this,
            getString(R.string.activity_main_must_logout_authorized_children),
            onLogoutClicked = {},
            onDismiss = { viewModel.logout() },
        )
    }

    private fun showFeatureDisabledDialog() {
        DialogManager.showInformationDialog(
            context = this,
            message = getString(R.string.feature_disabled_dialog_text),
            onPositive = {},
        )
    }

    private fun setChallengeNavigationVisible(isVisible: Boolean) {
        if (isVisible) {
            binding.btnShowChallenge.show()
            binding.btnShowChallengeTextView.show()
        } else {
            binding.btnShowChallenge.gone()
            binding.btnShowChallengeTextView.gone()
            binding.challengeSelectedBackground.gone()
        }
    }

    private fun showFragment(fragment: BaseFragment) {
        switchFragment(fragment, R.id.homeContentFrame, false)
    }

    /** bottom navigation */
    private fun animateSelectedNavIcon(selectedView: View) {

        var selectedViewPosition: Int? = null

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
            selectedViewPosition?.let {
                YoYo.with(Techniques.ZoomIn).duration(400).playOn(selectedView)
                homeIconBackgroundViewList[it].show()
                YoYo.with(Techniques.ZoomIn).duration(400).playOn(homeIconBackgroundViewList[it])
            }
            // todo , yoyo for background
        } catch (e: Exception) {
        }
    }
}

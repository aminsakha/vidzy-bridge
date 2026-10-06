package ir.vidzy.app.view.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.view.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.components.navigation.*
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityMainBinding
import ir.vidzy.app.feature.challenge.list.ChallengeFragment
import ir.vidzy.app.feature.download.DownloadVideoFragment
import ir.vidzy.app.feature.movies.SingleMoviesActivity
import ir.vidzy.app.feature.search.SearchFragment
import ir.vidzy.app.feature.serial.SerialActivity
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.feature.videoslist.VideoListActivity
import ir.vidzy.app.model.PromotionUiModel
import ir.vidzy.app.model.RemoteConfigInfoUiModel
import ir.vidzy.app.util.DeveloperToolsNotifier
import ir.vidzy.app.util.deeplink.handleDeepLink
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.HomeFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ir.kidzyland.core.ui.R as CoreUiR

@AndroidEntryPoint
class MainActivity : BaseActivity() {

    // Deep Link Actions
    companion object {
        const val ACTION_BUY_SUBSCRIPTION = "subscription"
        private const val TOAST_DELAY_TIME: Long = 1000
        const val PAGE_STATE_KEY = "page_state_key"
        const val IS_FROM_SPLASH_SCREEN = "isFromSplashScreen"
        private const val PAYMENT_URI_KEY = "payment_uri_key"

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

        fun showHomePage(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            intent.putExtra(PAGE_STATE_KEY, MainViewModel.MainPageState.HOME)
            context.startActivity(intent)
        }

        fun showChallengePage(context: Context) {
            if (context is MainActivity) {
                context.viewModel.setMainPageState(MainViewModel.MainPageState.CHALLENGE)
            } else {
                val intent = Intent(context, MainActivity::class.java)
                intent.putExtra(PAGE_STATE_KEY, MainViewModel.MainPageState.CHALLENGE)
                context.startActivity(intent)
            }
        }

        fun showPaymentResult(context: Context, uri: Uri) {
            if (context is MainActivity) {
                context.viewModel.extractionDataFromPaymentUri(uri)
            } else {
                val intent = Intent(context, MainActivity::class.java)
                intent.putExtra(PAYMENT_URI_KEY, uri.toString())
                context.startActivity(intent)
            }
        }
    }

    private val viewModel: MainViewModel by viewModels()
    lateinit var binding: ActivityMainBinding

    private var backedOnce = false

    private var lastShownPromotionId: String? = null

    private var selectedMainPage by mutableStateOf(MainViewModel.MainPageState.HOME)
    private var profileAvatarUrl by mutableStateOf<String?>(null)
    private var isChallengeNavigationVisible by mutableStateOf(true)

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

        checkNotificationPermission()

        onBackPressedDispatcher.addCallback(this) { onMainBackPressed() }
    }

    // Notification
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (BuildConfig.DEBUG && isGranted) {
                DeveloperToolsNotifier.show(this)
            }
        }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            if (BuildConfig.DEBUG) {
                DeveloperToolsNotifier.show(this)
            }
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            if (BuildConfig.DEBUG) {
                DeveloperToolsNotifier.show(this)
            }
        } else {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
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

                    MainViewModel.MainPageState.SEARCH -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.SEARCH)
                    }

                    MainViewModel.MainPageState.CHALLENGE -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.CHALLENGE)
                    }

                    else -> {
                        viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                    }
                }
            }

            with(intent.getBooleanExtra(IS_FROM_SPLASH_SCREEN, false)) {
                if (this) viewModel.mustCheckAuthorizedChildren()
            }

            intent.getStringExtra(PAYMENT_URI_KEY)?.let {
                viewModel.extractionDataFromPaymentUri(Uri.parse(it))
            }
        }

        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(
                link = this.toString(),
                source = if (intent.hasExtra("google.message_id") || intent.hasExtra("analytics_notification")) {
                    AppAnalyticsEvents.SourceScreens.NOTIFICATION
                } else {
                    AppAnalyticsEvents.SourceScreens.DEEPLINK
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
        initializeUsageTimerLocker(binding.usageTimerLockView.exitButton, onExitClick = {})

        binding.mainBottomNavigation.apply {
            ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
                val navigationBarInset =
                    insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
                val targetOffset =
                    resources.getDimensionPixelSize(
                        R.dimen.main_bottom_navigation_device_offset
                    )
                view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = (targetOffset - navigationBarInset).coerceAtLeast(0)
                }
                insets
            }
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent {
                ProvideVidzyTheme {
                    MainBottomNavigation(
                        selectedPage = selectedMainPage,
                        profileAvatarUrl = profileAvatarUrl,
                        isChallengeVisible = isChallengeNavigationVisible,
                        onItemClick = ::onBottomNavigationItemClick,
                    )
                }
            }
        }
    }

    private fun onBottomNavigationItemClick(page: MainViewModel.MainPageState) {
        if (page == MainViewModel.MainPageState.CHALLENGE &&
            viewModel.challengeEnabled.value == false
        ) {
            showFeatureDisabledDialog()
            return
        }
        if (viewModel.mainPageState.value == page) return

        val navigationItem =
            when (page) {
                MainViewModel.MainPageState.HOME -> AppAnalyticsEvents.NavigationItem.HOME
                MainViewModel.MainPageState.SEARCH -> AppAnalyticsEvents.NavigationItem.SEARCH
                MainViewModel.MainPageState.DOWNLOAD -> AppAnalyticsEvents.NavigationItem.DOWNLOADS
                MainViewModel.MainPageState.PROFILE -> AppAnalyticsEvents.NavigationItem.PROFILE
                MainViewModel.MainPageState.CHALLENGE -> AppAnalyticsEvents.NavigationItem.CHALLENGE
            }
        viewModel.sendNavigationItemClick(navigationItem)
        viewModel.setMainPageState(page)
    }

    private fun initObservers() {
        viewModel.mainPageState.observe(this) { mainPageState ->
            when (mainPageState) {
                MainViewModel.MainPageState.HOME -> {
                    selectedMainPage = mainPageState
                    showFragment(HomeFragment())
                }

                MainViewModel.MainPageState.PROFILE -> {
                    selectedMainPage = mainPageState
                    showFragment(ProfileFragment())
                }

                MainViewModel.MainPageState.SEARCH -> {
                    selectedMainPage = mainPageState
                    showFragment(SearchFragment())
                }

                MainViewModel.MainPageState.DOWNLOAD -> {
                    selectedMainPage = mainPageState
                    showFragment(DownloadVideoFragment())
                }

                MainViewModel.MainPageState.CHALLENGE -> {
                    if (viewModel.challengeEnabled.value == false) {
                        viewModel.setMainPageState(MainViewModel.MainPageState.HOME)
                        showFeatureDisabledDialog()
                    } else {
                        selectedMainPage = mainPageState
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
            isChallengeNavigationVisible = enabled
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
            profileAvatarUrl = user.avatar?.let(::createImageUrl)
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
            handleDeepLink(link = link, source = AppAnalyticsEvents.SourceScreens.BANNER)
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

    private fun showFragment(fragment: BaseFragment) {
        switchFragment(fragment, R.id.homeContentFrame, false)
    }

    internal fun navigateFromHomeBanner(link: String) {
        if (link.isNotBlank()) {
            handleDeepLink(link = link, source = AppAnalyticsEvents.SourceScreens.BANNER)
        }
    }

    internal fun navigateFromHomeCharacter(characterName: String) {
        VideoListActivity.showCharacterVideosActivity(this, characterName)
    }

    internal fun navigateFromHomeFilm(entityId: Long) {
        SingleMoviesActivity.showVideo(this, entityId, AppAnalyticsEvents.SourceScreens.HOME)
    }

    internal fun navigateFromHomeSerial(entityId: Long) {
        SerialActivity.showSerial(this, entityId, AppAnalyticsEvents.SourceScreens.HOME)
    }

    internal fun navigateFromHomeContent(entityId: Long) {
        SingleMoviesActivity.showVideo(this, entityId, AppAnalyticsEvents.SourceScreens.HOME)
    }

    internal fun navigateFromHomeToFilms() {
        FilmsActivity.showMoviesActivity(this)
    }

    internal fun navigateFromHomeToSerials() {
        CollectionActivity.showCollectionActivity(this)
    }

    internal fun navigateFromHomeToSubscription() {
        SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
    }

    internal fun navigateFromHomeToContentList(typeId: String, tagName: String?) {
        val tag = tagName?.takeIf { it.isNotBlank() } ?: typeId.takeIf { it.isNotBlank() }
        tag?.let { VideoListActivity.showTagDataActivity(this, listOf(it)) }
    }

    internal fun showHomeError(message: String) {
        Toaster.error(this, message)
    }

    internal fun navigateFromSearchSeason(entityId: Long, title: String) {
        VideoListActivity.showSeasonActivity(this, entityId, title)
    }

}

@Composable
private fun MainBottomNavigation(
    selectedPage: MainViewModel.MainPageState,
    profileAvatarUrl: String?,
    isChallengeVisible: Boolean,
    onItemClick: (MainViewModel.MainPageState) -> Unit,
) {
    val challengeLabel = stringResource(R.string.activity_main_challenge_tittle)
    val searchLabel = stringResource(R.string.activity_main_search_title)
    val homeLabel = stringResource(R.string.activity_main_home_tittle)
    val downloadsLabel = stringResource(R.string.activity_main_downloads_tittle)
    val profileLabel = stringResource(R.string.activity_main_profile_tittle)
    val items =
        remember(
            isChallengeVisible,
            profileAvatarUrl,
            challengeLabel,
            searchLabel,
            homeLabel,
            downloadsLabel,
            profileLabel,
        ) {
            buildList {
                if (isChallengeVisible) {
                    add(
                        VidzyBottomNavigationItem(
                            key = MainViewModel.MainPageState.CHALLENGE.name,
                            label = challengeLabel,
                            icon =
                                VidzyBottomNavigationIcon.Drawable(
                                    CoreUiR.drawable.ic_vidzy_bottom_navigation_challenge
                                ),
                        )
                    )
                }
                add(
                    VidzyBottomNavigationItem(
                        key = MainViewModel.MainPageState.SEARCH.name,
                        label = searchLabel,
                        icon =
                            VidzyBottomNavigationIcon.Drawable(
                                CoreUiR.drawable.ic_vidzy_search_magnifier
                            ),
                    )
                )
                add(
                    VidzyBottomNavigationItem(
                        key = MainViewModel.MainPageState.HOME.name,
                        label = homeLabel,
                        icon =
                            VidzyBottomNavigationIcon.Drawable(
                                CoreUiR.drawable.ic_vidzy_bottom_navigation_home
                            ),
                    )
                )
                add(
                    VidzyBottomNavigationItem(
                        key = MainViewModel.MainPageState.DOWNLOAD.name,
                        label = downloadsLabel,
                        icon =
                            VidzyBottomNavigationIcon.Drawable(
                                CoreUiR.drawable.ic_vidzy_bottom_navigation_download
                            ),
                    )
                )
                add(
                    VidzyBottomNavigationItem(
                        key = MainViewModel.MainPageState.PROFILE.name,
                        label = profileLabel,
                        icon = VidzyBottomNavigationIcon.Avatar(profileAvatarUrl),
                    )
                )
            }
        }

    VidzyBottomNavigation(
        items = items,
        selectedItemKey = selectedPage.name,
        onItemClick = { item -> onItemClick(MainViewModel.MainPageState.valueOf(item.key)) },
    )
}

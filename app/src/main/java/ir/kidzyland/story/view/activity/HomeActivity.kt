package ir.kidzyland.story.view.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityHomeBinding
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.NightModeUiModel
import ir.kidzyland.story.playback.ui.service.MediaPlaybackService
import ir.kidzyland.story.slider.model.Slide
import ir.kidzyland.story.util.DeveloperToolsNotifier
import ir.kidzyland.story.util.deeplink.handleDeepLink
import ir.kidzyland.story.view.adapter.GridCategoriesAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.animateImageChange
import ir.kidzyland.story.view.utils.extension.animateSun
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.fadeIn
import ir.kidzyland.story.view.utils.extension.getCatGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.isVpnActive
import ir.kidzyland.story.view.utils.extension.loadAvatarImage
import ir.kidzyland.story.view.utils.extension.openAppPageInMarket
import ir.kidzyland.story.view.utils.extension.openUrlInBrowser
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeActivity : BaseActivity() {

    override fun activityName(): String = "HomeActivity"

    companion object {
        const val IS_FROM_SPLASH_SCREEN = "isFromSplashScreen"
    }

    private lateinit var binding: ActivityHomeBinding
    private var backedOnce = false
    private var appAccessEnabled = true
    private var loginEnabled = true
    private var challengeEnabled = true
    private var pendingIntentData: Intent? = null
    private var pendingIntentHandled = false

    private val viewModel: HomeViewModel by viewModels()

    private var filteredCategories: MutableList<CategoryUiModel> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FirebaseMessaging.getInstance().subscribeToTopic("KidzyStory")
        pendingIntentData = intent

        initView()
        initObservers()
        viewModel.fetchRemoteConfig()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            },
        )

        checkNotificationPermission()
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

    private fun handleIntentData(intent: Intent?) {

        intent?.let { intent ->
            with(intent.getBooleanExtra(IS_FROM_SPLASH_SCREEN, false)) {
                if (this) viewModel.mustCheckAuthorizedChildren()
            }
        }

        // check for payment or deep link data
        intent?.data?.apply { executeDeepLink(toString(), this) }
    }

    private fun executeDeepLink(
        link: String,
        dataUri: android.net.Uri,
        onOpenBrowser: (String) -> Unit = { openUrlInBrowser(it) },
    ) =
        handleDeepLink(
            link = link,
            dataUri = dataUri,
            onEditProfile = { onProfileClickHandler() },
            onOpenCategory = { category ->
                StoryListActivity.showList(context = this@HomeActivity, category = category)
            },
            onShowChallengeList = { ChallengeActivity.showChallenge(this) },
            onOpenBrowser = onOpenBrowser,
            isAppAccessEnabled = appAccessEnabled,
            isLoginEnabled = loginEnabled,
            isChallengeEnabled = challengeEnabled,
            onBlockedAppAccess = { showAppAccessUnavailableDialog() },
            onBlockedLogin = { showLoginUnavailableDialog() },
            onBlockedChallenge = { showChallengeUnavailableDialog() },
        )

    override fun onStart() {
        viewModel.playMainIntroSong(this)
        viewModel.isMute.value?.let { viewModel.updateMusicSetting(it) }
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = viewModel.isMusicMute()
        viewModel.getProfile()
        viewModel.loadHomeData()
        viewModel.updateNightMode()
    }

    private fun initView() =
        with(binding) {
            binding.slider.setSlidePadding(0)
            binding.slider.setOnPageChanged {}

            binding.slider.setItemClickListener { _, _, index, _ -> handleSliderAction(index) }

            playMute.setStoryClickListener {
                viewModel.sendNavigationItemClickedEvent(
                    navItemName = AppAnalyticsEvents.NavigationItem.PLAY_MUTE
                )
                viewModel.toggleMainIntro()
            }

            btnSearch.setStoryClickListener {
                viewModel.sendNavigationItemClickedEvent(
                    navItemName = AppAnalyticsEvents.NavigationItem.SEARCH
                )
                SearchActivity.showSearch(this@HomeActivity)
            }

            btnChallenge.setStoryClickListener {
                if (!challengeEnabled) {
                    showChallengeUnavailableDialog()
                    return@setStoryClickListener
                }
                viewModel.sendNavigationItemClickedEvent(
                    navItemName = AppAnalyticsEvents.NavigationItem.CHALLENGE
                )
                ChallengeActivity.showChallenge(this@HomeActivity)
            }

            btnProfileParent.setStoryClickListener {
                viewModel.sendNavigationItemClickedEvent(
                    navItemName = AppAnalyticsEvents.NavigationItem.PROFILE
                )
                onProfileClickHandler()
            }

            userAvatarParent.setStoryClickListener {
                viewModel.sendNavigationItemClickedEvent(
                    navItemName = AppAnalyticsEvents.NavigationItem.PROFILE
                )
                onProfileClickHandler()
            }

            // category list
            val rowCount = getCatGridSize()
            val layoutManager = RtlGridLayoutManager(this@HomeActivity, rowCount)
            categoryList.layoutManager = layoutManager
            categoryList.itemAnimator = DefaultItemAnimator()
            categoryList.setHasFixedSize(true)

            categoryList.adapter =
                GridCategoriesAdapter(
                    arrayListOf(),
                    onClick = { category ->
                        StoryListActivity.showList(this@HomeActivity, category)
                        category.name?.let { viewModel.sendSelectCategoryEvent(category.name) }
                    },
                )

            setUpNightModeButton(viewModel.getNightModeState())
        }

    private fun onProfileClickHandler() {
        if (viewModel.isUserLoggedIn()) ProfileActivity.showProfile(this@HomeActivity)
        else
            showLoginActivity(
                showToast = false,
                notLoginText = getString(R.string.error_not_login_profile),
            )
    }

    private fun initObservers() {
        viewModel.sliders.observe(this) { sliders ->
            if (sliders.isEmpty()) {
                binding.slider.gone()
            } else {
                binding.slider.show()
                binding.slider.removeAllViews()
                binding.slider.addSlides(
                    sliders.map { bannerModel -> Slide(createImageUrlFromHash(bannerModel.image)) }
                )
                binding.slider.setAutoSlide(true)

                binding.slider.unFade()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.homeNoData.gone()
            binding.btnSearch.show()
            if (isLoading) showLoadingDialog() else hideLoadingDialog()
        }

        viewModel.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        viewModel.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        viewModel.homeDataEmptyStateCause.observe(this) { state ->
            if (!viewModel.isCategoriesLoaded())
                when (state) {
                    EmptyStateCauseUiModel.Internet -> showInternetError()
                    EmptyStateCauseUiModel.Data -> showNoDataView()
                    EmptyStateCauseUiModel.None -> hideNoData()
                    else -> showServerError()
                }
            else hideNoData()
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.needForceLogout.observe(this) { if (it) showMustLogoutDialog() }

        viewModel.profileUpdated.observe(this) { user ->
            binding.userAvatar.loadAvatarImage(imageUrl = user.avatar)
            if (viewModel.isUserLoggedIn()) {
                binding.btnProfileParent.hide()
                binding.userAvatarParent.show()
            } else {
                binding.userAvatarParent.hide()
                binding.btnProfileParent.show()
            }
        }

        viewModel.remoteConfigReady.observe(this) { remoteConfigModel ->
            appAccessEnabled = remoteConfigModel.appAccessEnable
            loginEnabled = remoteConfigModel.loginEnable
            challengeEnabled = remoteConfigModel.challengeEnable
            updateChallengeVisibility()
            if (!appAccessEnabled) {
                showAppAccessUnavailableDialog()
                return@observe
            }
            handlePendingIntentData()
            if (remoteConfigModel.isUpdateReady) {
                DialogManager.showUpdateAppDialog(
                    this,
                    remoteConfigModel.title,
                    remoteConfigModel.description,
                    remoteConfigModel.newFeatures,
                    onPositive = {
                        openAppPageInMarket(
                            directLink = remoteConfigModel.link,
                            podBoxLink = remoteConfigModel.podBoxLink,
                        )
                    },
                    onDismiss = { if (remoteConfigModel.isForceUpdate) finish() },
                    !remoteConfigModel.isForceUpdate,
                    viewModel.isNightMode(),
                )
            } else {
                checkVPN()
            }
        }

        viewModel.isMute.observe(this) { isMute -> changeStateOfBgSongImage(isMute) }

        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                // Sunset effect
                binding.bgHomeBack.setImageResource(R.drawable.bg_home_circle_day)
                binding.bgHome.setImageResource(R.drawable.bg_home_circle_night)
                binding.bgHome.fadeIn(1000)
                binding.bgHomeCloud.animateImageChange(R.drawable.bg_home_cloud_night)
                binding.parandeh.animateSun(rising = false)
            } else {
                // Sunrise effect
                binding.bgHomeBack.setImageResource(R.drawable.bg_home_circle_night)
                binding.bgHome.setImageResource(R.drawable.bg_home_circle_day)
                binding.bgHome.fadeIn(1000)
                binding.bgHomeCloud.animateImageChange(R.drawable.bg_home_cloud_day)
                binding.parandeh.animateSun(rising = true)
            }
            updateListNightMode()
        }

        viewModel.categories.observe(this) { categories ->
            organizeCategoriesAndAddToAdapter(categories)
        }
    }

    private fun handleSliderAction(index: Int) {
        val banner = viewModel.getSelectedSlider(index) ?: return

        val link = banner.link?.trim()

        viewModel.sendBannerClickedEvent(banner.entityId.toString())

        link ?: return

        if (link.isBlank()) return

        try {
            executeDeepLink(
                link = link,
                dataUri = link.toUri(),
                onOpenBrowser = { browserLink ->
                    if (banner.openWithWebView) WebViewActivity.show(this, browserLink)
                    else openUrlInBrowser(browserLink)
                },
            )
        } catch (e: Exception) {}
    }

    private fun setUpNightModeButton(nightMode: String) {
        val icon: Int
        val nextMode: NightModeUiModel
        val messageRes: Int
        val toastIcon: Int

        when (nightMode) {
            NightModeUiModel.NIGHT.name -> {
                icon = R.drawable.ic_nm_moon
                nextMode = NightModeUiModel.DAY
                messageRes = R.string.night_mode_day
                toastIcon = R.drawable.ic_sun_selected
            }

            NightModeUiModel.DAY.name -> {
                icon = R.drawable.ic_nm_sun
                nextMode = NightModeUiModel.AUTO
                messageRes = R.string.night_mode_auto
                toastIcon = R.drawable.ic_auto_night_mode_selected
            }

            else -> {
                icon = R.drawable.ic_nm_sun_moon
                nextMode = NightModeUiModel.NIGHT
                messageRes = R.string.night_mode_night
                toastIcon = R.drawable.ic_moon_selected
            }
        }

        binding.btnNightMode.apply {
            setIcon(icon)
            setStoryClickListener {
                viewModel.changeNighMode(nextMode)
                viewModel.sendNavigationItemClickedEvent(
                    navItemName = AppAnalyticsEvents.NavigationItem.NIGHT_MODE
                )
                Toaster.message(
                    context = this@HomeActivity,
                    messageRes = messageRes,
                    iconRes = toastIcon,
                    duration = Toast.LENGTH_SHORT,
                )
                setUpNightModeButton(nextMode.name)
            }
        }
    }

    private fun updateListNightMode() {
        // apply nightMode on every categories to change title color
        if (filteredCategories.isNotEmpty()) {
            filteredCategories.forEach { it.nightMode = viewModel.isNightMode() }
            binding.categoryList.adapter?.notifyItemRangeChanged(
                0,
                filteredCategories.size,
                GridCategoriesAdapter.PAYLOAD_NIGHT_MODE,
            )
        }
    }

    private fun organizeCategoriesAndAddToAdapter(categories: List<CategoryUiModel>?) {
        if (!categories.isNullOrEmpty()) {
            // remove news
            filteredCategories = categories.toMutableList()

            filteredCategories.forEach { it.nightMode = viewModel.isNightMode() }
            binding.categoryList.adapter?.let {
                (it as GridCategoriesAdapter).addAll(filteredCategories)
            }
        }
    }

    /** Error in ui */
    private fun showInternetError() {
        binding.homeNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry,
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            lifecycleScope.launch { viewModel.loadHomeData() }
        }
        binding.btnSearch.gone()
        binding.homeNoData.show()
    }

    private fun showServerError() {
        binding.homeNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry,
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            lifecycleScope.launch { viewModel.loadHomeData() }
        }
        binding.homeNoData.show()
        binding.btnSearch.gone()
    }

    private fun showNoDataView() {
        binding.homeNoData.setData(
            R.drawable.bg_transparent,
            R.string.error_no_collection_found_for_this_category,
            R.string.retry,
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            lifecycleScope.launch { viewModel.getCategories() }
        }
        binding.homeNoData.show()
        binding.btnSearch.gone()
    }

    private fun hideNoData() {
        binding.homeNoData.gone()
        binding.btnSearch.show()
    }

    private fun updateChallengeVisibility() {
        if (challengeEnabled) binding.btnChallenge.show() else binding.btnChallenge.gone()
    }

    private fun handlePendingIntentData() {
        if (pendingIntentHandled) return
        pendingIntentHandled = true
        handleIntentData(pendingIntentData)
        pendingIntentData = null
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute) binding.playMute.setIcon(R.drawable.ic_mute_music)
        else binding.playMute.setIcon(R.drawable.ic_play_music)
    }

    private fun handleBackPressed() {
        if (!backedOnce) {
            Toaster.exitMessage(this@HomeActivity)
            backedOnce = true
            Handler().postDelayed({ backedOnce = false }, 3000)
        } else {
            finish()
        }
    }

    private fun checkVPN() {
        if (isVpnActive())
            DialogManager.showVPNisOnDialog(
                this,
                getString(R.string.dialog_vpn_is_on_title),
                getString(R.string.dialog_vpn_is_on_comment),
                onPositive = {},
                onDismiss = {},
                true,
                viewModel.isNightMode(),
            )
    }

    private fun showMustLogoutDialog() {
        DialogManager.showLogOutDialog(
            this,
            getString(R.string.activity_home_must_logout_authorized_children),
            onPositive = {},
            onDismiss = { viewModel.logout() },
            closeDialogWhenClickOutside = false,
            nightMode = viewModel.isNightMode(),
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingIntentData = intent
        pendingIntentHandled = false
        handlePendingIntentData()
    }

    override fun onDestroy() {
        if (applicationContext.isMyServiceRunning(MediaPlaybackService::class.java)) {
            stopService(Intent(this, MediaPlaybackService::class.java))
        }

        super.onDestroy()
        viewModel.stopMainIntoSong()
    }
}

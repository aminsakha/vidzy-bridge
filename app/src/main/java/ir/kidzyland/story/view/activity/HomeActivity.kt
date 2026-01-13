package ir.kidzyland.story.view.activity

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.session.MediaControllerCompat
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityHomeBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.util.DeveloperToolsNotifier
import ir.kidzyland.story.util.services.MediaPlaybackConstants.EXTRA_ENTITY_ID
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.adapter.GridCategoriesAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.dialog.DialogManager.showLoadingDialog
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_EDIT_PROFILE
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_FAV_LIST
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_CATEGORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY_DETAILS
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.animateImageChange
import ir.kidzyland.story.view.utils.extension.animateSun
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.fadeIn
import ir.kidzyland.story.view.utils.extension.getCatGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.isVpnActive
import ir.kidzyland.story.view.utils.extension.loadAvatar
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


    // Deep Link Actions
    companion object {
        const val IS_FROM_SPLASH_SCREEN = "isFromSplashScreen"
        const val SHOW_PLAYER = "showPlayer"

        fun createPlayerIntent(context: Context): Intent {
            return Intent(
                context,
                HomeActivity::class.java
            ).apply {
                putExtra(SHOW_PLAYER, "showPlayer")
            }

        }
    }

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (BuildConfig.DEBUG && isGranted) {
                DeveloperToolsNotifier.show(this)
            }
        }

    private fun maybeShowDeveloperToolsNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                DeveloperToolsNotifier.show(this)
            } else {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            DeveloperToolsNotifier.show(this)
        }
    }
    private lateinit var binding: ActivityHomeBinding
    private var backedOnce = false

    private val viewModel: HomeViewModel by viewModels()

    private var filteredCategories: MutableList<TagTreeModel> = mutableListOf()

    private lateinit var mediaBrowser: MediaBrowserCompat


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FirebaseMessaging.getInstance().subscribeToTopic("KidzyStory")
        handleIntentData(intent)

        initView()
        initObservers()
        viewModel.checkForUpdate()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackPressed()
            }
        })

        if (BuildConfig.DEBUG) {
            maybeShowDeveloperToolsNotification()
        }


    }

    private fun handleIntentData(intent: Intent?) {

        intent?.let { intent ->
            intent.getStringExtra(SHOW_PLAYER)?.let {
                if (it == "showPlayer") {
                    initMediaBrowserCompat()
                }
            }

            with(intent.getBooleanExtra(IS_FROM_SPLASH_SCREEN, false)) {
                if (this)
                    viewModel.mustCheckAuthorizedChildren()
            }

        }

        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this)
        }
    }

    private fun handleDeepLink(dataUri: Uri) {
        when {
            dataUri.toString().contains(ACTION_OPEN_STORY, ignoreCase = true) -> {
                dataUri.getQueryParameter("productId")?.let { productId ->
                    try {
                        SingleStoryActivity.playStory(this, productId.toLong())
                    } catch (e: NumberFormatException) {
                    }
                }
            }

            dataUri.toString().contains(ACTION_OPEN_STORY_DETAILS, ignoreCase = true) -> {
                dataUri.let {
                    dataUri.getQueryParameter("productId")?.let { productId ->
                        try {
                            StoryDetailsActivity.showStory(
                                this,
                                productId.toLong(),
                                storyStationType = EventManager.StoryStationType.FROM_HOME_ACTIVITY_DEEPLINK
                            )
                        } catch (e: NumberFormatException) {

                        }
                    }
                }
            }

            dataUri.toString().contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                if (viewModel.isLoggedIn())
                    ProfileActivity.showProfile(this)
                else
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_profile)
                    )
            }

            dataUri.toString().contains(ACTION_OPEN_CATEGORY, ignoreCase = true) -> {
                viewModel.makeTagTreeModelFromUri(uri = dataUri.toString())?.let {
                    StoryListActivity.showList(
                        context = this@HomeActivity,
                        category = it
                    )
                }

            }

            dataUri.toString().contains(ACTION_FAV_LIST, ignoreCase = true) -> {
                FavouritesActivity.showFaves(this)
            }

            else -> {}
        }
    }


    override fun onStart() {
        viewModel.playMainIntro(this)
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = viewModel.isMusicMute()

        if (applicationContext.isMyServiceRunning(MediaPlaybackService::class.java)) {
            viewModel.updateMusicSettingWithPlayer()
        }

        viewModel.getProfile()
        loadData()
        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }

    private fun loadData() {
        if (!viewModel.isSlidersLoaded())
            viewModel.getSliders()
        else if (!viewModel.isCategoriesLoaded()) {
            viewModel.getCategories()
        }
    }


    override fun onDestroy() {
        if (applicationContext.isMyServiceRunning(
                MediaPlaybackService::class.java
            )
        ) {
            stopService(Intent(this, MediaPlaybackService::class.java))
        }

        super.onDestroy()
        viewModel.stopMainInto()
    }

    private fun initView() = with(binding) {

        // toggle bg song

        binding.slider.setSlidePadding(0)
        binding.slider.setOnPageChanged {

        }

        binding.slider.setItemClickListener { _, _, index, _ ->
            handleSliderAction(index)
        }

        playMute.setStoryClickListener {
            viewModel.toggleMainIntro()
        }

        btnSearch.setStoryClickListener {
            viewModel.sendSearchFromHomePageEvent()
            SearchActivity.showSearch(this@HomeActivity)
        }

        btnChallenge.setStoryClickListener {
            ChallengeActivity.showChallenge(this@HomeActivity)
        }

        btnProfileParent.setStoryClickListener {
            if (viewModel.isUserLoggedIn())
                ProfileActivity.showProfile(this@HomeActivity)
            else
                showLoginActivity(
                    true,
                    notLoginText = getString(R.string.error_not_login_profile)
                )
        }

        userAvatarParent.setStoryClickListener {
            AppLog.d("user login clicked $applicationContext")
            AppLog.e("user error")
            if (viewModel.isUserLoggedIn())
                ProfileActivity.showProfile(this@HomeActivity)
            else
                showLoginActivity(
                    true,
                    notLoginText = getString(R.string.error_not_login_profile)
                )

        }

        // category list
        val rowCount = getCatGridSize()
        val layoutManager = RtlGridLayoutManager(this@HomeActivity, rowCount)
        categoryList.layoutManager = layoutManager
        categoryList.itemAnimator = DefaultItemAnimator()
        categoryList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                R.dimen.margin_padding_small
            ) - 2 * resources.getDimensionPixelOffset(
                R.dimen.margin_padding_xxxLarge
            )) / rowCount

        categoryList.adapter =
            GridCategoriesAdapter(itemWidth, arrayListOf(), onClick = { category ->
                StoryListActivity.showList(this@HomeActivity, category)
                category.name?.let {
                    viewModel.sendSelectCategoryEvent(category.name)
                }
            })

        setUpNightModeButton(viewModel.getNightModeState())
    }

    private fun handleSliderAction(index: Int) {
        val banner = viewModel.getSelectedSlider(index)
            ?: return AppLog.e("HomeActivity -> No banner found for index: $index")

        val link = banner.link?.trim()
            ?: return AppLog.e("HomeActivity -> Invalid banner link for index: $index")

        if (link.isBlank())
            return AppLog.e("HomeActivity -> Blank banner link for index: $index")

        viewModel.sendBannerClickedEvent(link)

        if (link.startsWith("http", ignoreCase = true)) {
            if (banner.openWithWebView)
                WebViewActivity.show(this, link)
            else
                openUrlInBrowser(link)
            return
        }

        try {
            handleDeepLink(link.toUri())
        } catch (e: Exception) {
            AppLog.e("HomeActivity -> Unable to handle deep link: ${e.message}")
        }
    }

    private fun setUpNightModeButton(nightMode: String) {
        val icon: Int
        val nextMode: NightMode
        val messageRes: Int
        val toastIcon: Int

        when (nightMode) {
            NightMode.NIGHT.name -> {
                icon = R.drawable.ic_nm_moon
                nextMode = NightMode.DAY
                messageRes = R.string.night_mode_day
                toastIcon = R.drawable.ic_sun_selected
            }

            NightMode.DAY.name -> {
                icon = R.drawable.ic_nm_sun
                nextMode = NightMode.AUTO
                messageRes = R.string.night_mode_auto
                toastIcon = R.drawable.ic_auto_night_mode_selected
            }

            else -> {
                icon = R.drawable.ic_nm_sun_moon
                nextMode = NightMode.NIGHT
                messageRes = R.string.night_mode_night
                toastIcon = R.drawable.ic_moon_selected
            }
        }

        binding.btnNightMode.apply {
            setIcon(icon)
            setStoryClickListener {
                viewModel.changeNighMode(nextMode)
                viewModel.sendUserChangedNightModeEvent(nextMode.name)
                Toaster.message(
                    context = this@HomeActivity,
                    messageRes = messageRes,
                    iconRes = toastIcon,
                    duration = Toast.LENGTH_SHORT
                )
                setUpNightModeButton(nextMode.name)
            }
        }
    }


    private fun initObservers() {

        viewModel.sliders.observe(this) { sliders ->
            if (sliders.isEmpty()) {
                binding.slider.gone()
            } else {
                binding.slider.show()
                binding.slider.removeAllViews()
                binding.slider.addSlides(sliders.map { bannerModel ->
                    Slide(createImageUrlFromHash(bannerModel.image))
                })
                binding.slider.setAutoSlide(true)
                YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                    .playOn(binding.slider)
                binding.slider.unFade()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.homeNoData.gone()
            binding.btnSearch.show()
            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.homeDataEmptyStateCause.observe(this) { state ->
            if (!viewModel.isCategoriesLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.needForceLogout.observe(this) {
            if (it)
                showMustLogoutDialog()
        }


        viewModel.profileUpdated.observe(this) { user ->
            binding.userAvatar.loadAvatar(user.avatar)
            if (viewModel.isUserLoggedIn()) {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            } else {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            }

        }

        viewModel.updateReady.observe(this) { updateModel ->

            if (updateModel.isUpdateReady) {
                DialogManager.showUpdateAppDialog(
                    this,
                    updateModel.title,
                    updateModel.description,
                    updateModel.newFeatures,
                    onPositive = {
                        openAppPageInMarket(
                            directLink = updateModel.link,
                            podBoxLink = updateModel.podBoxLink
                        )
                    },
                    onDismiss = {
                        if (updateModel.isForceUpdate)
                            finish()
                    },
                    !updateModel.isForceUpdate,
                    viewModel.isNightMode()
                )
            } else {
                checkVPN()
            }
        }

        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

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

    private fun updateListNightMode() {
        // apply nightMode on every categories to change title color
        if (filteredCategories.isNotEmpty()) {
            filteredCategories.forEach { it.nightMode = viewModel.isNightMode() }
            binding.categoryList.adapter?.notifyItemRangeChanged(
                0,
                filteredCategories.size,
                GridCategoriesAdapter.PAYLOAD_NIGHT_MODE
            )
        }
    }

    private fun organizeCategoriesAndAddToAdapter(categories: List<TagTreeModel>?) {
        if (!categories.isNullOrEmpty()) {
            //remove news
            filteredCategories = categories.toMutableList()

            filteredCategories.forEach { it.nightMode = viewModel.isNightMode() }
            binding.categoryList.adapter?.let {
                (it as GridCategoriesAdapter).addAll(
                    filteredCategories
                )
            }
        }
    }

    /**
     * Error in ui
     */
    private fun showInternetError() {
        binding.homeNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            viewModel.getCategories()
        }
        binding.btnSearch.gone()
        binding.homeNoData.show()
    }

    private fun showServerError() {
        binding.homeNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            viewModel.getCategories()
        }
        binding.homeNoData.show()
        binding.btnSearch.gone()
    }

    private fun showNoDataView() {
        binding.homeNoData.setData(
            R.drawable.bg_transparent,
            R.string.error_no_collection_found_for_this_category,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            viewModel.getCategories()
        }
        binding.homeNoData.show()
        binding.btnSearch.gone()
    }

    private fun hideNoData() {
        binding.homeNoData.gone()
        binding.btnSearch.show()
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setIcon(R.drawable.ic_mute_music)
        else
            binding.playMute.setIcon(R.drawable.ic_play_music)
    }

    private fun handleBackPressed() {
        if (!backedOnce) {
            Toaster.exitMessage(this@HomeActivity)
            backedOnce = true
            Handler().postDelayed({
                backedOnce = false
            }, 3000)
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
                onPositive = {
                },
                onDismiss = {
                },
                true,
                viewModel.isNightMode()
            )
    }

    private fun showMustLogoutDialog() {
        DialogManager.showLogOutDialog(
            this,
            getString(R.string.activity_home_must_logout_authorized_children),
            onPositive = {},
            onDismiss = {
                viewModel.logout()
            },
            closeDialogWhenClickOutside = false,
            nightMode = viewModel.isNightMode()
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }

    /**
     * background player classes
     */
    private fun initMediaBrowserCompat() {

        mediaBrowser = MediaBrowserCompat(
            this,
            ComponentName(this, MediaPlaybackService::class.java),
            MediaBrowserConnectionCallback(this), null
        ).apply {
            connect()
        }
    }

    private inner class MediaBrowserConnectionCallback(private val context: Context) :
        MediaBrowserCompat.ConnectionCallback() {
        override fun onConnected() {

            handleMediaBrowserConnected(context)

        }

        private fun handleMediaBrowserConnected(context: Context) {
            val mediaControllerCompat = MediaControllerCompat(context, mediaBrowser.sessionToken)
            val entityId = mediaControllerCompat.metadata?.getLong(EXTRA_ENTITY_ID) ?: return
            SingleStoryActivity.playStory(context, entityId)
        }

        override fun onConnectionSuspended() {}

        override fun onConnectionFailed() {}
    }

}

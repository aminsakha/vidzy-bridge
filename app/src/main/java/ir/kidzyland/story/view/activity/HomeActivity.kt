package ir.kidzyland.story.view.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityHomeBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.adapter.GridCategoriesAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_EDIT_PROFILE
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_FAV_LIST
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_CAMPAIGN
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_CATEGORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_NEWS
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY_DETAILS
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_STORY_LIST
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
import ir.kidzyland.story.viewmodel.MainViewModel


@AndroidEntryPoint
class HomeActivity : BaseActivity() {

    override fun activityName(): String = "HomeActivity"


    // Deep Link Actions
    companion object {
        const val IS_FROM_SPLASH_SCREEN = "isFromSplashScreen"
        const val SHOW_PLAYER = "showPlayer"
    }


    private lateinit var binding: ActivityHomeBinding
    private var backedOnce = false

    private val viewModel: HomeViewModel by viewModels()

    private var filteredCategories: MutableList<TagTreeModel> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FirebaseMessaging.getInstance().subscribeToTopic("KidzyStory")
        handleIntentData(intent)

        initView()
        initObservers()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackPressed()
            }
        })
    }

    private fun handleIntentData(intent: Intent?) {

        intent?.let { intent ->
            intent.getStringExtra(SHOW_PLAYER)?.let {
                if (it == "showPlayer") {
                    MainViewModel.selectedStoryModel?.let {
                        viewModel.sendOpenPlayerByNotificationEvent(
                            MainViewModel.selectedStoryModel!!.persianName
                                ?: ""
                        )
                        SingleStoryActivity.playStory(this, MainViewModel.selectedStoryModel!!)
                    }
                }
            }

            with(intent.getBooleanExtra(IS_FROM_SPLASH_SCREEN, false)) {
                if (this)
                    viewModel.mustCheckAuthorizedChildren()
            }

        }

        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(ACTION_OPEN_CAMPAIGN, ignoreCase = true) -> {
                try {
                    CampaignActivity.showCampaign(this)
                } catch (e: NumberFormatException) {
                    finish()
                }
            }

            link.contains(ACTION_OPEN_STORY, ignoreCase = true) -> {
                dataUri?.lastPathSegment?.let {
                    try {
                        SingleStoryActivity.playStory(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_STORY_DETAILS, ignoreCase = true) -> {
                dataUri?.lastPathSegment?.let {
                    try {
                        StoryDetailsActivity.showStory(
                            this,
                            it.toLong(),
                            storyStationType = EventManager.StoryStationType.FROM_HOME_ACTIVITY_DEEPLINK
                        )
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                if (viewModel.isLoggedIn())
                    ProfileActivity.showProfile(this)
                else
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_profile)
                    )
            }

            link.contains(ACTION_STORY_LIST, ignoreCase = true) -> {
                //Do nothing
            }

            link.contains(ACTION_OPEN_CATEGORY, ignoreCase = true) -> {

                dataUri?.lastPathSegment?.let {
                    try {
                        StoryListActivity.showList(
                            this@HomeActivity,
                            it,
                            null,
                            null
                        )

                    } catch (e: NumberFormatException) {
//                        finish()
                    }
                }
            }

            link.contains(ACTION_FAV_LIST, ignoreCase = true) -> {
                FavouritesActivity.showFaves(this)
            }

            link.contains(ACTION_OPEN_NEWS, ignoreCase = true) -> {
                NewsActivity.showNews(this)
            }
        }
    }


    override fun onStart() {
        viewModel.playMainIntro(this)
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = viewModel.isMusicMute()
//        nightModeViewModel.checkNightModeForSwitch()

        if (applicationContext.isMyServiceRunning(MediaPlaybackService::class.java)) {
            viewModel.updateMusicSettingWithPlayer()
        }

        viewModel.getProfile()
        viewModel.checkForUpdate()
        loadData()
        viewModel.sendScreenViewEvent(activityName())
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

    private fun initView() {
        binding.apply {
            // toggle bg song

            binding.slider.setSlidePadding(0)
            binding.slider.setOnPageChanged {

            }

            binding.slider.setItemClickListener { _, _, index, _ ->
                handleSliderAction(index)
            }

            binding.slider.setOnViewPagerClicked {
                // nothing
            }

            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

            btnNotification.setStoryClickListener {
                NewsActivity.showNews(this@HomeActivity)
            }

            btnSearch.setStoryClickListener {
                viewModel.sendSearchFromHomePageEvent()
                SearchActivity.showSearch(this@HomeActivity)
            }

            btnDownload.setStoryClickListener {
                if (viewModel.isLoggedIn()) {
                    viewModel.openDownloadPageEvent()
                    startActivity(Intent(this@HomeActivity, DownloadActivity::class.java))
                } else {
                    viewModel.sendOpenLoginFromClickOnFavePagePage()
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_downloaded_list_story)
                    )
                }
            }

            btnFavList.setStoryClickListener {
                if (viewModel.isLoggedIn()) {
                    viewModel.openFavePage()
                    FavouritesActivity.showFaves(this@HomeActivity)
                } else {
                    viewModel.sendOpenLoginFromClickOnFavePagePage()
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_fav_list_story)
                    )
                }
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
        }
    }

    private fun handleSliderAction(index: Int) {
        val banner = viewModel.getSelectedSlider(index)
        viewModel.sendBannerClickedEvent(banner?.link ?: "")


//        banner?.link =  "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/category/&tagTreeCode=63cccd2c8e7d3&tagModelName=&selectedCollectionId=7519671"
//        banner?.link =  "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/category/&tagTreeCode=63cccdd46d41a&tagModelName=&selectedCollectionId="
//        banner?.link = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/details/&productId=46093678"
//        banner?.link = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/list"
//        banner?.link = "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/campaign"

        if (!banner?.link.isNullOrEmpty()) {
            if (banner?.link?.contains(DEEPLINK_DOMAIN) == true) {
                handleDeepLink(banner.link, banner.link.toUri())
            } else {
                banner?.link?.let { openUrlInBrowser(it) }
            }
        }
    }

    private fun setUpNightModeButton(nightMode: String) {
        when (nightMode) {
            NightMode.NIGHT.name -> {
                binding.btnNightMode.apply {
                    setIcon(R.drawable.ic_nm_moon)
                    setStoryClickListener {
                        changeNighMode(NightMode.DAY)
                        Toaster.message(
                            context = this@HomeActivity,
                            messageRes = R.string.night_mode_day,
                            iconRes = R.drawable.ic_sun_selected,
                            duration = Toast.LENGTH_SHORT
                        )
                    }
                }
            }

            NightMode.DAY.name -> {
                binding.btnNightMode.apply {
                    setIcon(R.drawable.ic_nm_sun)
                    setStoryClickListener {
                        changeNighMode(NightMode.AUTO)
                        Toaster.message(
                            context = this@HomeActivity,
                            messageRes = R.string.night_mode_auto,
                            iconRes = R.drawable.ic_auto_night_mode_selected,
                            duration = Toast.LENGTH_SHORT
                        )
                    }
                }
            }

            else -> {
                binding.btnNightMode.apply {
                    setIcon(R.drawable.ic_nm_sun_moon)
                    setStoryClickListener {
                        changeNighMode(NightMode.NIGHT)
                        Toaster.message(
                            context = this@HomeActivity,
                            messageRes = R.string.night_mode_night,
                            iconRes = R.drawable.ic_moon_selected,
                            duration = Toast.LENGTH_SHORT
                        )
                    }
                }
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

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
/*            if (notLoggedIn) {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            } else {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            }*/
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

            //update nightMode times
            updateModel.startDay?.let {
                viewModel.setStartDay(updateModel.startDay)
            }

            updateModel.endDay?.let {
                viewModel.setEndDay(updateModel.endDay)
            }


            viewModel.updateDownloadLimitCount(updateModel.freeDownloadLimitCount)
            updateModel.storyLimitCountForGuestUser?.let {
                viewModel.setStoryLimitCountForGuest(updateModel.storyLimitCountForGuestUser)
            }

            viewModel.updateUserChangedSliderTimerCount(updateModel.userChangedSliderTimerCount)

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
                    isNightMode()
                )
            } else {
                checkVPN()
            }
        }

        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

        nightModeViewModel.isNightMode.observe(this) { nightMode ->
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

        nightModeViewModel.nightModeSwitch.observe(this) { nightMode ->
            setUpNightModeButton(nightMode)
        }

        viewModel.categories.observe(this) { categories ->
            organizeCategoriesAndAddToAdapter(categories)
        }
    }

    private fun updateListNightMode() {
        // apply nightMode on every categories to change title color
        if (filteredCategories.isNotEmpty()) {
            filteredCategories.forEach { it.nightMode = isNightMode() }
            binding.categoryList.adapter?.notifyDataSetChanged()
        }
    }

    private fun organizeCategoriesAndAddToAdapter(categories: List<TagTreeModel>?) {
        if (!categories.isNullOrEmpty()) {
            //remove news
            filteredCategories = categories.filterNot { category ->
                category.code == BuildConfig.SLIDERS_TAG_UNIQUE_ID
            }.toMutableList()

            filteredCategories.forEach { it.nightMode = isNightMode() }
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
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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

    private fun hideSystemUi() {
        binding.root.systemUiVisibility = (View.SYSTEM_UI_FLAG_LOW_PROFILE
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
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
        if (this.isVpnActive())
            DialogManager.showVPNisOnDialog(
                this,
                getString(R.string.dialog_vpn_is_on_title),
                getString(R.string.dialog_vpn_is_on_comment),
                onPositive = {
                },
                onDismiss = {
                },
                true,
                isNightMode()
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
            nightMode = isNightMode()
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }
}
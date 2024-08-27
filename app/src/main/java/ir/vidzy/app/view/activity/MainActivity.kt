package ir.vidzy.app.view.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
import ir.vidzy.app.view.dialog.DialogManager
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

    }

    private val viewModel: MainViewModel by viewModels()
    private val subscriptionViewModel: SubscriptionViewModel by viewModels()
    private var backedOnce = false
    private var allowToShowPromotionDialog = true

    private val isMarketType = BuildConfig.FLAVOR == "bazaar" || BuildConfig.FLAVOR == "myket"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        handleIntentData(intent)
        initView()
        initObservers()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }

    private fun initView() {

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        viewModel.checkProgressiveDownloaderFiles(this)

        userAvatar.setTvFocusableChange()

        btnShowMore.setVidzyClickListener {
            homeLists.smoothScrollToPosition((homeLists.layoutManager as LinearLayoutManager).findLastVisibleItemPosition() + 1)
        }

        // searchBox
        btnShowSearchBox.setTvFocusableChange()
        btnShowSearchBox.setVidzyClickListener {
            viewModel.sendClickOnSearchIconHomePage()
            SearchActivity.showSearch(this)
        }

        // collection
        btnShowCollection.setTvFocusableChange()
        btnShowCollection.setVidzyClickListener {
            viewModel.sendClickOnCollectionIconHomePage()
            showCollectionActivity()
        }

        //film products
        btnShowFilms.setTvFocusableChange()
        btnShowFilms.setVidzyClickListener {
            viewModel.sendClickOnFilmIconHomePage()
            FilmsActivity.showMoviesActivity(this)
        }

        //downloads
        btnShowDownloads.setTvFocusableChange()
        btnShowDownloads.setVidzyClickListener {
            viewModel.clickOnDownloadIconHomePage()
            DownloadVideoActivity.showDownloadActivity(
                this,
                DownloadVideoActivity.State.NORMAL_MODE
            )
        }

        // favourites products
        userFavourites.setTvFocusableChange()
        userFavourites.setVidzyClickListener {
            GridVideoListActivity.showFavouritesActivity(this)
        }

        // toggle bg song
        playMute.setTvFocusableChange()
        playMute.setVidzyClickListener {
            viewModel.toggleMainIntro()
        }

        //premium
        btnShowPremium.setTvFocusableChange()
        btnShowPremium.setVidzyClickListener {
            viewModel.clickOnPremiumIconHomePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
        }

        //home lists
        initHomeList()

        // check subscription
        subscriptionViewModel.loadSubscriptionsPlans(false)

    }

    private fun scrollHomeIcons() {
        try {

            lifecycleScope.launch(Dispatchers.IO) {
                iconsScrollView.post { iconsScrollView.smoothScrollTo(0, iconsScrollView.bottom) }
                delay(1000)
                iconsScrollView.post { iconsScrollView.smoothScrollTo(0, iconsScrollView.top) }
            }

        } catch (e: Exception) {
            e.stackTrace
        }
    }

    private fun showCollectionActivity() {
        startActivity(Intent(this, CollectionActivity::class.java))
    }

    private fun initHomeList() {
        val layoutManager = LinearLayoutManager(this)

        homeLists.layoutManager = layoutManager
        homeLists.itemAnimator = DefaultItemAnimator()
        homeLists.setHasFixedSize(true)
        homeLists.itemAnimator = null
        homeLists.itemAnimator?.changeDuration = 0
        homeLists.setItemViewCacheSize(20)


        homeLists.adapter = HomeVideosAdapter(arrayListOf(), onVideoClick = { video ->
            when {
                video.isVideo() -> {
                    viewModel.sendClickOnVideo(video.title, video.type)
                    SingleVideoActivity.showVideo(this, video)
                }

                video.isSeason() -> SeasonActivity.showSeason(this, video.entityId, video.title)
                video.isSerial() -> SeasonActivity.showSerial(this, video.entityId, video.title)
            }
        }, onBannerClick = { banner ->
            // send fire base
            viewModel.sendClickOnHomeBanner(banner.title)
            // open deep link
            handleBannerAction(banner)
        }, scrolledToEndBannerList = {
            viewModel.sendHomeBannerEndList()
        })

        homeLists.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0) {
                    //send event to firebase
                    viewModel.sendHomeScreenEndListEvent()
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                try {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        changeShowMoreButtonState(!recyclerView.canScrollVertically(-1))
                    }
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }
        })
    }

    private fun showNoInternetEmptyState() {
        homeNoData.setData(
            R.drawable.bg_connection_error_fullscreen,
            R.string.error_no_network,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.loadHomeData()
            }
        )
        homeNoData.show()

    }

    private fun showServerEmptyState() {
        homeNoData.setData(
            R.drawable.bg_server_error_fullscreen,
            R.string.error_server_timeout,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.loadHomeData()
            }
        )
        homeNoData.show()
    }

    private fun hideEmptyState() {
        homeNoData.hide()
    }

    private fun changeShowMoreButtonState(show: Boolean) {
        if (show) {
            btnShowMore.show()
        } else {
            btnShowMore.hide()
        }

        homeLists.adapter?.let {
            if (it.itemCount == 0)
                btnShowMore.hide()
        }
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

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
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
                        DownloadVideoActivity.showDownloadActivity(
                            this,
                            DownloadVideoActivity.State.OFFLINE_MODE
                        )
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
            userAvatar.getImageView().loadAvatar(user.avatar)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            Handler(Looper.getMainLooper()).postDelayed({
                messageEvent.showToast(this)
            }, TOAST_DELAY_TIME)
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                setDefaultIconToAvatar()
                userAvatar.setVidzyClickListener {
                    viewModel.clickOnProfileIconHomePage()
                    showLoginActivity(true)
                }
            } else {
                userAvatar.setVidzyClickListener {
                    ProfileActivity.showProfile(this)
                }
            }
        }

        viewModel.videoEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.None -> hideEmptyState()
                else -> {
                    showNoInternetEmptyState()
                }
            }
        }

        // lists
        viewModel.homeVideos.observe(this) { videoGroups ->
            homeLists.adapter?.let {
                (it as HomeVideosAdapter).addAllToPosition(0, videoGroups)
                scrollToTheTop()
                if (videoGroups.size > 0)
                    scrollHomeIcons()
            }
        }

        viewModel.videosLoading.observe(this) {
            homeNoData.hide()
            homeLoading.changeState(it)
            if (!it) {
                homeLists.unFade()
            }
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
                            handleDeepLink(link, Uri.parse(link))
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

        // background music
        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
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


    private fun scrollToTheTop() {
        try {
            homeLists.post {
                try {
                    homeLists.scrollTo(0, 0)
                    changeShowMoreButtonState(!homeLists.canScrollVertically(-1))
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }
        } catch (e: Exception) {
            Logger.e(e)
        }
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute) {
            playMute.setIcon(R.drawable.ic_mute_bg_song)
            MusicManager.backgroundMusicIsMute = true
        } else {
            playMute.setIcon(R.drawable.ic_play_bg_song)
            MusicManager.backgroundMusicIsMute = false
        }
    }

    private fun handleIntentData(intent: Intent?) {
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(ACTION_OPEN_SUBSCRIPTION, ignoreCase = true) -> {
                var subscriptionId: Long? = null
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                }

                SubscriptionActivity.showSubscription(
                    this,
                    redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                    selectedSubscriptionId = subscriptionId
                )
            }

            link.contains(ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }

            link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SeasonActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SeasonActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SeasonActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SeasonActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                ProfileActivity.showProfile(this)
            }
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
        try {
            homeLists.scrollTo(0, 0)
        } catch (e: Exception) {
            Logger.e(e)
        }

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
        userAvatar.setIcon(R.mipmap.ic_default_avatar)
    }

    override fun onSaveInstanceState(outState: Bundle, outPersistentState: PersistableBundle) {
//        super.onSaveInstanceState(outState, outPersistentState)
    }


    private fun handleBannerAction(banner: HomeModel) {
        if (!banner.link.isNullOrEmpty()) {
            if (banner.link.contains(DEEPLINK_DOMAIN)) {
                handleDeepLink(banner.link, Uri.parse(banner.link))
            } else {
                openUrlInBrowser(banner.link)
            }
        }
    }

}
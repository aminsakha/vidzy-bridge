package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzy.logger.Logger.d
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.HomeVideosAdapter
import ir.vidzy.app.view.adapter.MainMenuAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import kotlinx.android.synthetic.main.activity_main.*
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
    }

    private val viewModel: MainViewModel by viewModels()
    private var backedOnce = false

    private var mainMenuVisible = false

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
        // main menu
        initMainMenu()
        btnMainMenu.setVidzyClickListener {
            animateMainMenu()
        }

        btnShowMore.setVidzyClickListener {
            homeLists.smoothScrollToPosition((homeLists.layoutManager as LinearLayoutManager).findLastVisibleItemPosition() + 1)
        }

        // searchBox
        btnShowSearchBox.setVidzyClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        // favourites products
        userFavourites.setVidzyClickListener {
            if (viewModel.isLoggedIn()) {
                startActivity(Intent(this, FavouritesActivity::class.java))
            } else {
                showLoginActivity(true)
            }
        }
        // toggle bg song
        playMute.setVidzyClickListener {
            viewModel.toggleMainIntro()
        }

        //home lists
        initHomeList()

    }

    private fun initHomeList() {
        val layoutManager = LinearLayoutManager(this)

        homeLists.layoutManager = layoutManager
        homeLists.itemAnimator = DefaultItemAnimator()
        homeLists.setHasFixedSize(true)
        homeLists.itemAnimator = null
        homeLists.itemAnimator?.changeDuration = 0

        homeLists.adapter = HomeVideosAdapter(arrayListOf(), onClick = { video ->
            when {
                video.isVideo() -> {
                    viewModel.sendClickOnVideo(video.title)
                    SingleVideoActivity.showVideo(this, video)
                }
                video.isSeason() -> SeasonActivity.showSeason(this, video.entityId, video.title)
                video.isSerial() -> SeasonActivity.showSerial(this, video.entityId, video.title)
            }
        })

        homeLists.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                try {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        changeShowMoreButtonState(!recyclerView.canScrollVertically(-1))
                    }
                } catch (e: Exception) {
                }
            }
        })
    }

    private fun initMainMenu() {
        val layoutManager = RtlGridLayoutManager(this, 4)
        mainMenuGrid.layoutManager = layoutManager
        mainMenuGrid.itemAnimator = DefaultItemAnimator()
        mainMenuGrid.setHasFixedSize(true)
        mainMenuGrid.adapter = MainMenuAdapter(arrayListOf(), onClick = { serial ->
            closeMainMenuInstantly()
            SeasonActivity.showSerial(this, serialId = serial.id, serial.name)
        })
        mainMenuGrid.addOnScrollListener(object : EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                //TODO: unComment this to activate pagination
//                viewModel.getAllSerials()
            }
        })
    }

    private fun showNoInternetEmptyState() {
        homeNoData.setData(R.drawable.ic_no_connection, R.string.error_no_network, R.string.retry) {
            hideEmptyState()
            viewModel.loadHomeData()
        }
        homeNoData.show()
    }

    private fun showServerEmptyState() {
        homeNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_server_timeout,
            R.string.retry
        ) {
            hideEmptyState()
            viewModel.loadHomeData()
        }
        homeNoData.show()
    }

    private fun hideEmptyState() {
        homeNoData.hide()
    }

    private fun showSerialNoInternetEmptyState() {
        mainMenuNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_no_network,
            R.string.retry
        ) {
            hideEmptyState()
            viewModel.loadHomeData()
        }
        mainMenuNoData.show()
    }

    private fun showSerialServerEmptyState() {
        mainMenuNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_server_timeout,
            R.string.retry
        ) {
            hideSerialEmptyState()
            viewModel.loadHomeData()
        }
        mainMenuNoData.show()
    }

    private fun hideSerialEmptyState() {
        mainMenuNoData.hide()
    }

    private fun changeShowMoreButtonState(show: Boolean) {
        if (show) {
            btnShowMore.show()
        } else {
            btnShowMore.hide()
        }
    }

    /**
     * Observers
     */

    private fun initObservers() {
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
                userAvatar.setVidzyClickListener {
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
                EmptyStateCause.Internet -> showNoInternetEmptyState()
                EmptyStateCause.None -> hideEmptyState()
                else -> showServerEmptyState()
            }
        }

        viewModel.serialEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showSerialNoInternetEmptyState()
                EmptyStateCause.None -> hideSerialEmptyState()
                else -> showSerialServerEmptyState()
            }
        }

        // main menu (serials)
        viewModel.serialsLoading.observe(this) { isLoading ->
            hideSerialEmptyState()
            mainMenuLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { serials ->
            mainMenuGrid.adapter?.let { (it as MainMenuAdapter).addAll(serials) }
        }

        // lists
        viewModel.homeVideos.observe(this) { videoGroups ->
            homeLists.adapter?.let {
                (it as HomeVideosAdapter).addAllToPosition(0, videoGroups)
                scrollToTheTop()
            }
        }

        viewModel.videosLoading.observe(this) {
            homeNoData.hide()
            homeLoading.changeState(it)
            btnShowMore.changeFadeState(!it)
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
                    openAppPageInMarket(
                        directLink = updateModel.link,
                        podBoxLink = updateModel.podBoxLink
                    )
                },
                onDismiss = {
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
            DialogManager.showPromotionDialog(this, promotionModel, onOpenLink = { link ->
                if (viewModel.isUserLoggedIn()) {
                    // bye free subscription plan
                    viewModel.activeFreeSubscriptionPlan()
                } else {
                    showLoginActivity()
                }
                viewModel.sendBannerClickedEvent()
            }, onDismiss = {
                // do nothing
            })

        }

        // background music
        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

        viewModel.isActivatedFreePlan.observe(this) {
            if (it) {
                // show the dialog
                DialogManager.showInformationDialog(
                    this,
                    getString(R.string.free_subscription_plan_activated)
                ) {
                    // dismiss the dialog
                }
            }
        }
    }

    private fun scrollToTheTop() {
        try {
            homeLists.post {
                try {
                    homeLists.scrollTo(0, 0)
                } catch (e: Exception) {
                }
            }
        } catch (e: Exception) {
        }
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            playMute.setIcon(R.drawable.ic_mute_bg_song)
        else
            playMute.setIcon(R.drawable.ic_play_bg_song)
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
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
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

    /**
     *  MainMenu animations
     */
    private fun closeMainMenuInstantly() {
        mainMenuParent.translationX =
            resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat()
        mainMenuVisible = false
    }

    private fun animateMainMenu() {
        val mainMenuAnimator = if (mainMenuVisible) {
            ValueAnimator.ofFloat(
                0f,
                resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat()
            )
        } else {
            ValueAnimator.ofFloat(
                resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat(),
                0f
            )
        }

        mainMenuAnimator?.apply {
            duration = 500L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { animation ->
                try {
                    mainMenuParent.translationX = animation.animatedValue as Float
                } catch (e: Exception) {
                }
            }

            addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(p0: Animator?) {
                }

                override fun onAnimationEnd(p0: Animator?) {
                    mainMenuVisible = !mainMenuVisible
                }

                override fun onAnimationCancel(p0: Animator?) {

                }

                override fun onAnimationRepeat(p0: Animator?) {
                }

            })

            start()
        }
    }

    override fun onResume() {
        super.onResume()

        viewModel.initializeBackgroundMusicState(this)
        viewModel.getProfile()
        viewModel.loadHomeData()
        viewModel.checkForUpdate()
    }

    override fun onStart() {
        super.onStart()
        try {
            homeLists.scrollTo(0, 0)
        } catch (e: Exception) {
        }
        closeMainMenuInstantly()

    }

    override fun onStop() {
        super.onStop()
        closeMainMenuInstantly()
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopMainInto()
    }

    override fun onBackPressed() {
        if (mainMenuVisible) {
            animateMainMenu()
        } else if (!backedOnce) {
            Toaster.exitMessage(this@MainActivity)
            backedOnce = true
            Handler().postDelayed({
                backedOnce = false
            }, 3000)
        } else {
            finish()
        }
    }

}
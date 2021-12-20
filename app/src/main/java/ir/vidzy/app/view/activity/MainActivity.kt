package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.HomeVideosAdapter
import ir.vidzy.app.view.adapter.MainMenuAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.dialog.EditProfileDialog
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.activity_search.*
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

    }

    private val viewModel: MainViewModel by viewModels()
    private var backedOnce = false

    private var mainMenuVisible = false

    private var editProfileDialog: DialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel.updateActiveSubscriptionStatus()

        handleIntentData(intent)
        initView()
        initObservers()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }


    private fun initView() {
        homeNoData.setData(R.drawable.ic_no_connection, R.string.error_no_network, R.string.retry) {
            homeNoData.hide()
            viewModel.loadHomeData()
        }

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
        userFavouritesParent.setVidzyClickListener {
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

        showPooya.setVidzyClickListener {
            if (viewModel.isLoggedIn()) {
                startActivity(Intent(this, PooyaLiveShowActivity::class.java))
            } else {
                showLoginActivity(true)
            }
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
            userAvatar.loadAvatar(user.avatar)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                userAvatarParent.setVidzyClickListener {
                    showLoginActivity(true)
                }
            } else {
                userAvatarParent.setVidzyClickListener {
                    showEditProfileDialog()
                }
            }
        }

        viewModel.noConnectionError.observe(this) { noConnection ->
            if (noConnection) {
                if (!viewModel.isHomeDataLoaded())
                    homeNoData.show()
            } else {
                // hide noData
                homeNoData.hide()
            }
        }

        // main menu (serials)
        viewModel.serialsLoading.observe(this) { isLoading ->
            mainMenuLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { serials ->
            mainMenuGrid.adapter?.let { (it as MainMenuAdapter).addAll(serials) }
        }

        // lists
        viewModel.newQueryVideos.observe(this) { videoGroups ->
            homeLists.adapter?.let {
                (it as HomeVideosAdapter).addAllToPosition(0, videoGroups)
                scrollToTheTop()
            }
        }

        viewModel.newTagsVideos.observe(this) { videoGroups ->
            homeLists.adapter?.let {
                (it as HomeVideosAdapter).addAll(videoGroups)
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
            if (updateModel.isUpdateReady)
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

        // edit profile
        viewModel.dismissEditProfilePopup.observe(this) { dismiss ->
            if (dismiss) {
                editProfileDialog?.dismiss()
            }
        }

        viewModel.avatars.observe(this) { avatars ->
            editProfileDialog?.let {
                (it as EditProfileDialog).setAvatars(avatars)
            }
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.subscriptionActivated.observe(this) { activated ->
            if (activated) {
                homeLists.adapter?.let { (it as HomeVideosAdapter).updateSubscriptionStatus() }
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

        viewModel.isMute.observe(this, { isMute ->
            changeStateOfBgSongImage(isMute)
        })
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            playMute.setImageResource(R.drawable.ic_mute_bg_song)
        else
            playMute.setImageResource(R.drawable.ic_play_bg_song)
    }

    private fun handleIntentData(intent: Intent?) {
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }
            link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
                dataUri?.getQueryParameter("redirectUrl")?.substringAfterLast('/')?.let {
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
                dataUri?.getQueryParameter("redirectUrl")?.substringAfterLast('/')?.let {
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
                dataUri?.getQueryParameter("redirectUrl")?.substringAfterLast('/')?.let {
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
                showEditProfileDialog()
            }
        }
    }

    private fun showEditProfileDialog() {
        editProfileDialog = DialogManager.showEditProfileDialog(
            this,
            viewModel.getUserName(this),
            viewModel.getUserAge(),
            viewModel.getUserAvatar(),
            onNewData = { name, age, avatar ->
                viewModel.updateProfile(name, age, avatar)
            }, viewModel.getSubscriptionTimeLeft(), onBuySubscription = {
                viewModel.sendOpenSubscriptionFromProfilePage()
                viewModel.sendMetrixOpenSubscriptionFromProfilePage()
                lifecycleScope.launch {
                    editProfileDialog?.dismiss()
                    delay(1000)
                    SubscriptionActivity.showSubscription(
                        this@MainActivity,
                        BuildConfig.PAYMENT_REDIRECT_URL
                    )
                }
            }, onLogout = {
                showConfirmLogoutDialog()
            })
        viewModel.getAvatars()
    }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialog(this,
            getString(R.string.dialog_logout_message),
            onPositive = {
                viewModel.logout()
            }, onNegative = {
                // just dismiss dialog, do nothing
            })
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
        viewModel.isMute.value?.let {
            changeStateOfBgSongImage(it)
        }
        viewModel.getProfile()
        viewModel.loadHomeData()
        viewModel.checkForUpdate()
        viewModel.getSubscriptionTimeEnds()
    }

    override fun onStart() {
        viewModel.playMainIntro(this)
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
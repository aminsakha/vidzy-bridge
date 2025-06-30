package ir.kidzyland.story.view.activity

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.MotionEvent
import android.view.View
import android.widget.RelativeLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.messaging.FirebaseMessaging
import com.zhuinden.livedatacombinetuplekt.combineTuple
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityMainBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.dialog.StoryDetailsDialog
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_EDIT_PROFILE
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_FAV_LIST
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY_DETAILS
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_STORY_LIST
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isFade
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.loadAvatar
import ir.kidzyland.story.view.utils.extension.openAppPageInMarket
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.StoryImageView
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.MainViewModel


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    override fun activityName(): String = "MainActivity"

    private fun showStoryDetailsDialog(
        storyModel: StoryModel,
        isLogin: Boolean,
        isFav: Boolean,
        isDownloaded: Boolean,
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onPlayClick: (Long, String) -> Unit,
        closeDialogWhenClickOutside: Boolean
    ) {

        viewModel.sendOpenStoryByStationEvent(
            storyModel.persianName ?: "",
            EventManager.StoryStationType.FROM_HOME_ACTIVITY_DETAIL
        )
        storyDetailsDialog?.dismiss()
        storyDetailsDialog = DialogManager.showStoryDetailsDialog(
            this,
            storyModel,
            isLogin,
            isFav,
            isDownloaded,
            onFavClick,
            onShareClick,
            onPlayClick,
            closeDialogWhenClickOutside = closeDialogWhenClickOutside
        )
    }


    // Deep Link Actions
    companion object {
        var storyDetailsDialog: StoryDetailsDialog? = null
        const val SHOW_PLAYER = "showPlayer"
    }


    private lateinit var binding: ActivityMainBinding
    private var backedOnce = false

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleUiForLowMemoryDevices()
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

    private fun handleUiForLowMemoryDevices() {
        binding.bgImage1.setImageResource(R.drawable.bg_no_anim_low_memory_1)
        binding.bgImage2.setImageResource(R.drawable.bg_no_anim_low_memory_2)
        binding.bgImage3.setImageResource(R.drawable.bg_no_anim_low_memory_3)
        binding.bgImage4.setImageResource(R.drawable.bg_no_anim_low_memory_4)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }

    private fun handleIntentData(intent: Intent?) {

        intent?.getStringExtra(SHOW_PLAYER)?.let {
            if (it == "showPlayer") {
                viewModel.sendOpenPlayerByNotificationEvent(
                    MainViewModel.selectedStoryModel!!.persianName ?: ""
                )
                SingleStoryActivity.playStory(this, MainViewModel.selectedStoryModel!!)
            }
        }
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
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
//                StoryListActivity.showList(this)
            }

            link.contains(ACTION_FAV_LIST, ignoreCase = true) -> {
                FavouritesActivity.showFaves(this)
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


        if (applicationContext.isMyServiceRunning(
                MediaPlaybackService::class.java
            )
        ) {
            viewModel.updateMusicSettingWithPlayer()
        }

        viewModel.getProfile()
        viewModel.checkForUpdate()
        loadData()

        viewModel.sendScreenViewEvent(activityName())
    }

    private fun loadData() {
        if (!viewModel.isStoriesLoaded() || MainViewModel.isDownloadTableChanged) {
            viewModel.getAllAudioStoriesOfMainPage()
            MainViewModel.isDownloadTableChanged = false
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

            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

            btnStoryList.setStoryClickListener {
//                StoryListActivity.showList(this@MainActivity)
            }

            btnSearch.setStoryClickListener {
                SearchActivity.showSearch(this@MainActivity)
            }

            btnDownload.setStoryClickListener {
                if (viewModel.isLoggedIn()) {
                    viewModel.openDownloadPageEvent()
                    startActivity(Intent(this@MainActivity, DownloadActivity::class.java))
                } else {
                    viewModel.sendOpenLoginFromClickOnFavePagePage()
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_fav_list_story)
                    )
                }

            }

            btnFavList.setStoryClickListener {
                if (viewModel.isLoggedIn()) {
                    viewModel.openFavePage()
                    FavouritesActivity.showFaves(this@MainActivity)
                } else {
                    viewModel.sendOpenLoginFromClickOnFavePagePage()
                    showLoginActivity(
                        true,
                        notLoginText = getString(R.string.error_not_login_fav_list_story)
                    )
                }
            }

            btnProfileParent.setStoryClickListener {
                showLoginActivity(true, notLoginText = getString(R.string.error_not_login_profile))
            }

            userAvatarParent.setStoryClickListener {
                ProfileActivity.showProfile(this@MainActivity)
            }
        }

    }


    private fun animateStoryListButton() {
        try {
            YoYo.with(Techniques.RubberBand)
                .delay(3000)
                .duration(800)
                .repeat(15)
                .playOn(binding.btnStoryList)
        } catch (e: Exception) {

        }
    }

    private fun initObservers() {
        combineTuple(
            viewModel.stories,
            viewModel.bgParentCreated
        ).observe(this) { (stories, bgParentCreated) ->

            binding.storiesParent.removeAllViews()
            binding.storiesParent.invalidate()

            if (viewModel.isStoriesLoaded() && bgParentCreated == true) {
                definePositions()
                val params = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                )
                stories?.forEachIndexed { index, story ->
                    if (index in 0 until viewModel.positions.size) {
                        val storyItem =
                            StoryImageView(
                                this,
                                story.previewImage,
                                viewModel.positions[index]
                            )

                        storyItem.setStoryClickListener {
                            viewModel.selectedStory = story
                            viewModel.getFavFromDb(story.id)
                        }
                        if (story.tags?.contains(MainViewModel.NEW_TAG) == true) {
                            storyItem.showIcon()
                        }

                        storyItem.showDownloadedIcon(story.isStoryDownloaded())
                        binding.storiesParent.addView(storyItem, params)
                    }
                }
                animateMainView()
                animateScreenForFirstTime()
            }
        }

        binding.bgParent.viewTreeObserver.addOnGlobalLayoutListener {
            viewModel.bgParentCreated.value = true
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
            if (!viewModel.isStoriesLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }


        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            } else {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            }
        }

        viewModel.profileUpdated.observe(this) { user ->
            binding.userAvatar.loadAvatar(user.avatar)
            if (viewModel.isLoggedIn()) {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            } else {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            }

        }

        viewModel.showPopUp.observe(this) { showPopUp ->
            if (showPopUp) {

                if (!viewModel.isLoggedIn()) {
                    viewModel.selectedStory!!.persianName?.let {
                        viewModel.sendOpenStoryAsGuestEvent(
                            viewModel.selectedStory!!.entityId,
                            it
                        )
                    }
                }



                showStoryDetailsDialog(
                    viewModel.selectedStory!!,
                    viewModel.isLoggedIn(),
                    viewModel.isFav.value!!,
                    viewModel.selectedStory!!.isStoryDownloaded(),
                    onFavClick = {
                        viewModel.toggleFavoriteState(it)

                    }, onShareClick = { entityId, title ->
                        viewModel.sendClickOnShare(entityId, title)

                    }, onPlayClick = { entityId, title ->

                        viewModel.sendPlayStoryByStationEvent(
                            title,
                            EventManager.StoryStationType.FROM_HOME_ACTIVITY_DETAIL
                        )

                        if (!viewModel.isLoggedIn())
                            viewModel.sendGuestOpenLoginPageFromStoryEvent(entityId, title)
                    },
                    closeDialogWhenClickOutside = true
                )
            }
        }

        viewModel.updateReady.observe(this) { updateModel ->

            viewModel.updateDownloadLimitCount(updateModel.freeDownloadLimitCount)
            updateModel.storyLimitCountForGuestUser?.let {
                viewModel.setStoryLimitCountForGuest(updateModel.storyLimitCountForGuestUser)
            }

            viewModel.updateUserChangedSliderTimerCount(updateModel.userChangedSliderTimerCount)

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
                    },
                    !updateModel.isForceUpdate,
                    isNightMode()
                )
        }

        viewModel.isMute.observe(this)
        { isMute ->
            changeStateOfBgSongImage(isMute)
        }

    }

    @SuppressLint("ClickableViewAccessibility")
    private fun animateScreenForFirstTime() {
        if (viewModel.runAnimateForFirstTime) {
            animateStoryListButton()
            viewModel.runAnimateForFirstTime = false
            binding.scrollView.apply {
                isSmoothScrollingEnabled = true
                val lastChild = getChildAt(childCount - 1)
                val right = lastChild.right + paddingRight
                val animator = ObjectAnimator.ofInt(this, "scrollX", right)
                animator.duration = 10000
                animator.startDelay = 1000
                animator.start()
                binding.storiesParent.setOnTouchListener { v, event ->
                    when (event?.action) {
                        MotionEvent.ACTION_DOWN -> {
                            if (!viewModel.touchScreenForFirstTime) {
                                viewModel.touchScreenForFirstTime = true
                                animator.cancel()
                            }
                        }
                    }

                    v?.onTouchEvent(event) ?: true
                }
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
            viewModel.getAllAudioStoriesOfMainPage()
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
            viewModel.getAllAudioStoriesOfMainPage()
        }
        binding.homeNoData.show()
        binding.btnSearch.gone()
    }

    private fun showNoDataView() {
        binding.homeNoData.setData(
            R.drawable.bg_transparent,
            R.string.error_no_story_found,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            binding.btnSearch.show()
            viewModel.getAllAudioStoriesOfMainPage()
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


    /**
     * animations
     */
    private fun animateMainView() {
        if (binding.storiesParent.isFade())
            YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.storiesParent)
    }

    private fun definePositions() {
        val xRatio = (binding.bgParent.width.toFloat() / 3707)
        val yRatio = binding.bgParent.height.toFloat() / 360
        viewModel.positions.addAll(StoryPosition.getHomeStoriesPosition(xRatio, yRatio))
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setIcon(R.drawable.ic_mute_music)
        else
            binding.playMute.setIcon(R.drawable.ic_play_music)
    }

    private fun handleBackPressed() {
        if (!backedOnce) {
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
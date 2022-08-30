package ir.kidzyland.story.view.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.RelativeLayout
import androidx.activity.viewModels
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityMainBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.dialog.StoryDetailsDialog
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.view.widget.StoryImageView
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.MainViewModel
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.widget_small_story.view.*


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    private fun showStoryDetailsDialog(
        storyModel: StoryModel,
        isLogin: Boolean,
        canPlay: Boolean,
        isFav: Boolean,
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onOpenClick: (Long, String) -> Unit,
    ) {
        storyDetailsDialog?.dismiss()
        storyDetailsDialog = DialogManager.showStoryDetailsDialog(
            this,
            storyModel,
            isLogin,
            canPlay,
            isFav,
            onFavClick,
            onShareClick,
            onOpenClick,
        )

    }

    private fun hideStoryDetailsDialog() {
        storyDetailsDialog?.dismiss()
        if (storyDetailsDialog != null)
            storyDetailsDialog = null
    }


    // Deep Link Actions
    companion object {
        var storyDetailsDialog: StoryDetailsDialog? = null
        private const val ACTION_OPEN_STORY = "stories"
        private const val ACTION_OPEN_STORY_DETAILS = "details"
        private const val ACTION_EDIT_PROFILE = "profile"
        private const val ACTION_STORY_LIST = "list"
        private const val ACTION_FAV_LIST = "faves"


    }


    private lateinit var binding: ActivityMainBinding
    private var backedOnce = false

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FirebaseMessaging.getInstance().subscribeToTopic("KidzyStory")
        binding.bgAnim.enableMergePathsForKitKatAndAbove(true)
        handleIntentData(intent)

        initView()
        initObservers()

    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntentData(intent)
    }

    private fun handleIntentData(intent: Intent?) {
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
                        StoryDetailsActivity.showStory(this, it.toLong())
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
                StoryListActivity.showList(this)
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
        viewModel.isMute.value = MusicManager.getInstance().isMute
        viewModel.getProfile()
        loadData()
    }

    private fun loadData() {
        if (!viewModel.isStoriesLoaded())
            viewModel.getAllAudioStoriesOfMainPage()
    }


    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopMainInto()
    }

    override fun onStop() {
        hideStoryDetailsDialog()
        super.onStop()
    }

    private fun initView() {
        binding.apply {
            homeNoData.setData(
                R.color.white_transparent_10,
                R.string.error_no_network,
                R.string.retry
            ) {
                homeNoData.gone()
                viewModel.getAllAudioStoriesOfMainPage()
            }

            // toggle bg song
            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

            btnStoryList.setStoryClickListener {
                startActivity(Intent(this@MainActivity, StoryListActivity::class.java))
            }

            btnFavList.setStoryClickListener {
                if (viewModel.isLoggedIn()) {
                    startActivity(Intent(this@MainActivity, FavouritesActivity::class.java))
                } else {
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

    private fun initObservers() {
        viewModel.stories.observe(this) { stories ->
            if (viewModel.isStoriesLoaded()) {
                binding.scrollView.isSmoothScrollingEnabled = true
                binding.scrollView.scrollToRight()
                definePositions()
                val params = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                )
                stories.forEachIndexed { index, story ->
                    val storyItem =
                        StoryImageView(this, story.previewImage, viewModel.positions[index])

                    storyItem.setStoryClickListener {
                        viewModel.selectedStory = story
                        viewModel.getFavFromDb(story.id)
                    }
                    if(story.tags?.contains(MainViewModel.NEW_TAG) == true){
                        storyItem.iconNew.show()
                    }
                    binding.storiesParent.addView(storyItem, params)
                }
                animateMainView()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.homeNoData.gone()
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
                showStoryDetailsDialog(
                    viewModel.selectedStory!!,
                    viewModel.isLoggedIn(),
                    viewModel.canPlayStory(),
                    viewModel.isFav.value!!,
                    onFavClick = {
                        viewModel.favStory(it)
                    }, onShareClick = { entityId, title ->
                        viewModel.sendClickOnShare(entityId, title)
                    }, onOpenClick = { entityId, title ->
                        viewModel.sendOpenStoryFromHomePageEvent(entityId, title)
                    }
                )
            }
        }


        viewModel.isMute.observe(this)
        { isMute ->
            changeStateOfBgSongImage(isMute)
        }

    }

    /**
     * Error in ui
     */
    private fun showInternetError() {
        binding.homeNoData.setData(
            R.color.white_transparent_10,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            viewModel.getAllAudioStoriesOfMainPage()
        }
        binding.homeNoData.show()
    }

    private fun showServerError() {
        binding.homeNoData.setData(
            R.drawable.bg_server_error,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            viewModel.getAllAudioStoriesOfMainPage()
        }
        binding.homeNoData.show()
    }

    private fun showNoDataView() {
        binding.homeNoData.setData(
            R.color.white_transparent_10,
            R.string.error_no_story_found,
            R.string.retry
        ) {
            binding.homeNoData.gone()
            viewModel.getAllAudioStoriesOfMainPage()
        }
        binding.homeNoData.show()
    }

    private fun hideNoData() {
        binding.homeNoData.gone()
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

    override fun onBackPressed() {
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
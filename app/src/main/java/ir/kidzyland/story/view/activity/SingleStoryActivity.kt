package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.Outline
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewOutlineProvider
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySingleStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.SingleVideoViewModel


@AndroidEntryPoint
class SingleStoryActivity : BaseActivity() {

    private lateinit var binding: ActivitySingleStoryBinding

    companion object {
        private const val EXTRA_STORY = "story_extra"
        private const val EXTRA_STORY_ID = "story_extra_id"


        fun playStory(context: Context, story: StoryModel) {
            val intent = Intent(context, SingleStoryActivity::class.java)
            intent.putExtra(EXTRA_STORY, story)
            context.startActivity(intent)
        }

        fun playStory(context: Context, storyId: Int) {
            val intent = Intent(context, SingleStoryActivity::class.java)
            intent.putExtra(EXTRA_STORY_ID, storyId)
            context.startActivity(intent)
        }

    }


    private val viewModel: SingleVideoViewModel by viewModels()
    private var isFullScreenForFirstTime = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingleStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializePlayer()
        handleIntentData()
        initViews()
        initObservers()
    }

    private fun handleIntentData() {
        // get game data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_STORY)) {
                setStory(getParcelable(EXTRA_STORY))
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.getOneStory(getInt(EXTRA_STORY_ID))
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }


    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                //dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }
        }
    }

    private fun initViews() {
        binding.StoryView.controllerAutoShow = false
        binding.StoryView.controllerShowTimeoutMs = 3000

        binding.StoryView.setControllerVisibilityListener { visibility ->
            if (visibility == View.VISIBLE) {
                binding.videoTitle.unFade()
            } else {
                binding.videoTitle.fade()
            }
        }


    }


    private fun setStory(story: StoryModel?) {
        story?.let {
            viewModel.setStory(it)

            if (!viewModel.getStorySliders().isNullOrEmpty())
                viewModel.getStorySliders()?.let { slides ->
                    binding.storiesSlider.addSlides(slides.map { imageHash ->
                        Slide(createImageUrlFromHash(imageHash))
                    })
                    binding.storiesSlider.show()
                }
            else
                viewModel.getStoryImage()?.let { image ->
                    binding.storyImage.loadImage(image)
                    binding.storyImage.show()
                }


            binding.videoTitle.text = viewModel.getStoryTitle()

            // check lock state
            /*     if (viewModel.isVideoLocked()) {
                     setLockedState()
                 } else {
                     setNotLockedState()
                 }*/

            isFullScreenForFirstTime = false
        }

    }


/*    private fun setLockedState() {
        binding.videoLoading.stop()
        binding.btnPlayVideo.setIcon(R.drawable.ic_lock_button)
        binding.btnPlayVideo.setVidzyClickListener { showBuySubscriptionDialog() }
    }*/

    private fun setNotLockedState() {
        binding.btnPlayVideo.setImageResource(R.drawable.ic_play_button)
        binding.btnPlayVideo.setStoryClickListener {
            if (viewModel.isStoryReady()) {
                playStory()
            } else {
                viewModel.getStory()
            }
        }
    }

    private fun playStory() {
        if (viewModel.isUserLoggedIn()) {
            viewModel.playStory()
            binding.btnPlayVideo.hide()
            binding.StoryView.setBackgroundResource(R.color.transparent)
        } else {
            showLoginActivity(true)
        }
    }

    private fun setNotPlayVideo() {
        binding.btnPlayVideo.show()
        binding.StoryView.setBackgroundResource(R.color.black_transparent_40)
    }

/*    private fun showBuySubscriptionDialog() {
        if (viewModel.isUserLoggedIn()) {
            viewModel.sendOpenSubscriptionFromSinglePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_SINGLE_REDIRECT_URL)
            MessageEvent(textRes = R.string.video_play_access_denied_error).showToast(this)
        } else
            showLoginActivity(true)
    }*/


    /**
     * Player
     */
    private fun initializePlayer() {
        viewModel.initialPlayer(this)
        binding.StoryView.hideController()
        binding.StoryView.player = viewModel.getPlayer()

    }


    private fun hideSystemUi() {
        binding.StoryView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LOW_PROFILE
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
    }


    /**
     * Observers
     */
    private fun initObservers() {
        viewModel.notLoggedIn.observe(this) { notLogin ->
            if (notLogin)
                showLoginActivity(true)
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.storyIsLoading.observe(this) {
            Logger.d("Video is Loading")
            binding.videoLoading.changeState(it)
            if (it) {
                binding.btnPlayVideo.hide()
            }
        }

        viewModel.needSubscription.observe(this) { locked ->
            if (locked) {
                binding.videoLoading.stop()
                setNotPlayVideo()
                //setLockedState()
            } else {
                setNotLockedState()
            }
        }

        viewModel.storyIsPlaying.observe(this) { isPlaying ->
            Logger.d("Video is Playing : $isPlaying")
            if (isPlaying) {
                if (!viewModel.isUserLoggedIn()) {
                    viewModel.pausePlayer()
                    showLoginActivity(true)
                } else {
                    binding.videoImage.gone()
                    binding.videoLoading.stop()
                    binding.btnPlayVideo.hide()
                }
                keepScreenOn()
            } else {
                if (!viewModel.isVideoLoading())
                    binding.btnPlayVideo.show()
                disableKeepScreenOn()
            }
        }

        viewModel.newStoryIsPlaying.observe(this) { title ->
            binding.videoTitle.text = title
        }


        viewModel.story.observe(this) {
            setStory(it)
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        if (viewModel.videoModelIsInitialized()) {
            viewModel.getStory()
        }

        MusicManager.getInstance().pauseMusic()
    }

    override fun onPause() {
        super.onPause()
        viewModel.pausePlayer()
        MusicManager.getInstance().resumeMusic()
    }

    override fun onDestroy() {
        viewModel.releasePlayer()
        super.onDestroy()
    }

    override fun onBackPressed() {
        showMainActivity()
    }


}
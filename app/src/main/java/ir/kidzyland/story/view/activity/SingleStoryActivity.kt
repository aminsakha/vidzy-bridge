package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySingleStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import kotlinx.android.synthetic.main.activity_single_story.*
import kotlinx.android.synthetic.main.activity_single_story.view.*
import kotlinx.android.synthetic.main.player_control_view.*
import kotlinx.android.synthetic.main.player_control_view.view.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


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

        fun playStory(context: Context, entityId: Long) {
            val intent = Intent(context, SingleStoryActivity::class.java)
            intent.putExtra(EXTRA_STORY_ID, entityId)
            context.startActivity(intent)
        }

    }


    private val viewModel: SingleStoryViewModel by viewModels()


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
        // get story data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_STORY)) {
                viewModel.setStory(getParcelable(EXTRA_STORY)!!)
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.getOneStory(getLong(EXTRA_STORY_ID))
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)

    }


    private fun initViews() {
        binding.apply {
            storyTitle.text = viewModel.getStoryTitle()

            btnStoryText.setStoryClickListener {
                animateStoryTextParent()
            }
            storyText.movementMethod = ScrollingMovementMethod()

            btnPrevPic.setStoryClickListener {
                storiesSlider.slideToPrevPage()
            }
            btnNextPic.setStoryClickListener {
                storiesSlider.slideToNextPage()
            }

            btnback.setStoryClickListener {
                onBackPressed()
            }

            storiesSlider.setOnPageChanged {
                if(viewModel.storyIsPlaying.value == true) {
                    exo_pause.performClick()
                    exo_play.performClick()
                }
            }

        }

    }

    private fun animateStoryTextParent() {
        if (binding.storyTextParent.isFade()) {
            binding.storyTextParent.show()
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.storyTextParent)
        } else {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.storyTextParent)
            binding.storyTextParent.gone()
        }
    }


    private fun setStory(story: StoryModel?) {
        story?.let {
            //viewModel.setStory(it)
            viewModel.updateStory(it)

            if (!TextUtils.isEmpty(viewModel.getStoryText())) {
                viewModel.getStoryText()?.let { text ->
                    binding.storyText.text = text.htmlToString()
                }
            }

            if (!viewModel.getStorySliders().isNullOrEmpty())
                viewModel.getStorySliders()?.let { slides ->
                    binding.storiesSlider.addSlides(slides.map { imageHash ->
                        Slide(createImageUrlFromHash(imageHash))
                    })
                    binding.storyImage.gone()
                    binding.storiesSlider.show()
                    binding.btnPrevPic.show()
                    binding.btnNextPic.show()
                }
            else
                viewModel.getStoryImage()?.let { image ->
                    binding.storyImage.loadStoryImage(createImageUrlFromHash(image))
                    binding.storiesSlider.gone()
                    binding.storyImage.show()
                    binding.btnPrevPic.gone()
                    binding.btnNextPic.gone()
                }


            // check lock state
            /*     if (viewModel.isVideoLocked()) {
                     setLockedState()
                 } else {
                     setNotLockedState()
                 }*/

        }

    }


/*    private fun setLockedState() {
        binding.videoLoading.stop()
        binding.btnPlayVideo.setIcon(R.drawable.ic_lock_button)
        binding.btnPlayVideo.setVidzyClickListener { showBuySubscriptionDialog() }
    }*/

    private fun setNotLockedState() {

    }

    private fun playStory() {
        if (viewModel.isUserLoggedIn()) {
            viewModel.playStory()
            binding.storyView.setBackgroundResource(R.color.transparent)
        } else {
            showLoginActivity(true)
        }
    }

    private fun setNotPlayVideo() {
        binding.storyView.setBackgroundResource(R.color.black_transparent_40)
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
        viewModel.initialPlayer(this, binding.storyView)
        binding.storyView.apply {
            player = viewModel.getPlayer()
            exo_stop.setOnClickListener {
                viewModel.stopPlayer()
            }

        }
    }


    private fun hideSystemUi() {
        binding.storyView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LOW_PROFILE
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
            Logger.d("Story is Loading")
            //binding.videoLoading.changeState(it)
        }

        viewModel.needSubscription.observe(this) { locked ->
            if (locked) {
                //binding.videoLoading.stop()
                setNotPlayVideo()
                //setLockedState()
            } else {
                setNotLockedState()
            }
        }

        viewModel.storyIsPlaying.observe(this) { isPlaying ->
            Logger.d("Story is Playing : $isPlaying")
            if (isPlaying) {
                if (!viewModel.isUserLoggedIn()) {
                    viewModel.pausePlayer()
                    showLoginActivity(true)
                } else {
                    //binding.videoLoading.stop()
                    viewModel.playStory()
                    storyView.showController()
                }
                keepScreenOn()
            } else {
                disableKeepScreenOn()
            }
        }

        viewModel.story.observe(this) {
            setStory(it)
        }
    }


    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            delay(100)
            MusicManager.getInstance().pauseMusic()
        }
        hideSystemUi()
        if (viewModel.storyModelIsInitialized() && !viewModel.storyIsInitialized()) {
            viewModel.getStory()
        }

    }

    override fun onPause() {
        super.onPause()
        viewModel.pausePlayer()
    }


    override fun onDestroy() {
        viewModel.releasePlayer()
        super.onDestroy()
    }

    override fun onBackPressed() {
        if (binding.storyTextParent.isVisible())
            animateStoryTextParent()
        else
            showMainActivity()
    }


}
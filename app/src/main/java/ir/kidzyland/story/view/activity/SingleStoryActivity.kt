package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.ViewOutlineProvider
import android.view.Window
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzy.logger.Logger
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySingleStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import kotlinx.android.synthetic.main.activity_single_story.*
import kotlinx.android.synthetic.main.player_control_view.view.*
import kotlinx.coroutines.*
import kotlinx.coroutines.Dispatchers.IO
import java.util.*
import kotlin.concurrent.timerTask
import kotlin.math.roundToInt


@AndroidEntryPoint
class SingleStoryActivity : BaseActivity() {

    private var isPermitToRunTimer: Boolean = true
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

    var viewTimer = Timer()
    var isPermitToChangePage = true
    var isShowingState = true
    var pageTimer = Timer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        canPlayStory()
        binding = ActivitySingleStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializePlayer()
        handleIntentData()
        initViews()
        initObservers()
    }

    private fun canPlayStory() {
        if (!viewModel.canPlayStory()) {
            showLoginActivity(true, finish = true)
        }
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

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setupWith(playerParent)
            .setBlurAlgorithm(RenderScriptBlur(this))
            .setBlurRadius(4f)
            .setBlurAutoUpdate(true)

        binding.blurView.setOnClickListener() {
            toggleShowingPlayMode(true)
            hidePlayerAfter10Sec()
        }

        binding.storyTextParent.setOnClickListener() {
            toggleShowingPlayMode(true)
            hidePlayerAfter10Sec()
        }
        binding.storyText.setOnClickListener() {
            toggleShowingPlayMode(true)
            hidePlayerAfter10Sec()
        }


        // set image to background
        val picture = viewModel.storyModel.previewImage
        if (!picture.isNullOrEmpty()) {
            binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
        }

        // create responsive slider
        val width =
            resources.displayMetrics.widthPixels - 2 * resources.getDimension(R.dimen.single_slider_margin)
        val params = storiesSlider.layoutParams
        params.height = (width.roundToInt() / 1.78).roundToInt()
        storiesSlider.layoutParams = params

        goToNextPageAfterDelay()

        binding.apply {
            storyTitle.text = viewModel.getStoryTitle()

            btnStoryText.setStoryClickListener {
                animateStoryTextParent()
                toggleShowingPlayMode(true)
                hidePlayerAfter10Sec()
            }
            storyText.movementMethod = ScrollingMovementMethod()


            btnBack.setStoryClickListener {
                onBackPressed()
            }

            storiesSlider.setOnPageChanged {

                CoroutineScope(Dispatchers.Main).launch {
                    storyView.setShowMultiWindowTimeBar(false)
                }
                goToNextPageAfterDelay()
            }

            storiesSlider.setItemClickListener({ adapterView, view, i, l ->
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    hidePlayerAfter10Sec()
                }
            })

        }

        updateStoryPlayerUsingLoop()
    }

    private fun animateStoryTextParent() {
        if (binding.storyTextParent.isFade()) {
            binding.storyTextParent.show()
            binding.storiesSlider.fade()
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.storyTextParent)
        } else {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.storyTextParent)
            binding.storyTextParent.gone()
            binding.storiesSlider.unFade()
        }
    }


    private fun setStory(story: StoryModel?) {
        story?.let {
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

                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(storiesSlider)
                    binding.storiesSlider.unFade()
                }
            else
                viewModel.getStoryImage()?.let { image ->
                    val imageList = listOf(image)
                    binding.storiesSlider.addSlides(imageList.map {
                        Slide(createImageUrlFromHash(image))
                    })
                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(storiesSlider)
                    binding.storiesSlider.unFade()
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
        viewModel.initialPlayer(this)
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
/*        viewModel.notLoggedIn.observe(this) { notLogin ->
            if (notLogin)
                showLoginActivity(true)
        }*/

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.storyIsLoading.observe(this) { isLoading ->
            Logger.d("Story is Loading")
            //binding.videoLoading.changeState(it)

        }

        viewModel.slideIsLoading.observe(this) { isLoading ->
            Log.d("getStory", "isLoading   is :  $isLoading")

            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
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
                storyView.show()
                keepScreenOn()
                hidePlayerAfter10Sec()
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

    fun toggleShowingPlayMode(show: Boolean) {
        resize(binding.storiesSlider, show)
        if (show) {
            isShowingState = true
            binding.btnBack.unFade()
            binding.storyView.show()
            binding.btnStoryText.show()
        } else {
            isShowingState = false
            binding.btnBack.fade()
            binding.storyView.gone()
            binding.btnStoryText.hide()
        }
        removeSystemUi(window)
    }

    fun removeSystemUi(window: Window) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    fun hidePlayerAfter10Sec() {
        // Delay by 10 seconds
        if (isPermitToRunTimer) {
            isPermitToRunTimer = false
            viewTimer = Timer()
            Log.d("hidePlayer", "hidePlayerAfter10Sec: ")
            viewTimer.schedule(timerTask {
                isPermitToRunTimer = true
                lifecycleScope.launch {
                    withContext(Dispatchers.Main) {
                        Log.d("hidePlayer", "toggleShowingPlayMode: ")
                        toggleShowingPlayMode(false)
                    }
                }
            }, 10000)
        } else {
            viewTimer.cancel()
            isPermitToRunTimer = true
            hidePlayerAfter10Sec()
        }
    }

    fun goToNextPageAfterDelay() {
        // Delay by 10 seconds
        if (isPermitToChangePage) {
            isPermitToChangePage = false
            pageTimer = Timer()
            pageTimer.schedule(timerTask {
                isPermitToChangePage = true
                lifecycleScope.launch {
                    withContext(Dispatchers.Main) {
                        storiesSlider.slideToNextPage()
                    }
                }
            }, 10000)
        } else {
            pageTimer.cancel()
            isPermitToRunTimer = true
//            goToNextPageAfterDelay()
        }
    }

    private fun resize(view: View, showState: Boolean) {
        var scaleX = 1.05f
        var scaleY = 1.02f
        if (showState) {
            scaleX = 1f
            scaleY = 1f
        }
        view.animate().scaleX(scaleX).scaleY(scaleY)
    }


    private fun updateStoryPlayerUsingLoop() {
        CoroutineScope(IO).launch {
            delay(5000)
            CoroutineScope(Dispatchers.Main).launch {
                storyView.setShowMultiWindowTimeBar(false)
                updateStoryPlayerUsingLoop()
            }
        }
    }


}
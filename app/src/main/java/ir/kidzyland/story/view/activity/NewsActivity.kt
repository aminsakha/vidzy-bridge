package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.net.toUri
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityNewsBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_EDIT_PROFILE
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_FAV_LIST
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_OPEN_STORY_DETAILS
import ir.kidzyland.story.view.utils.DeepLinkAddress.ACTION_STORY_LIST
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.openUrlInBrowser
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.NewsViewModel
import kotlin.math.roundToInt

@AndroidEntryPoint
class NewsActivity : BaseActivity() {
    override fun activityName(): String = "NewsActivity"

    companion object {

        private const val DEEPLINK_DOMAIN = "kidzy.land"
        fun showNews(context: Context) {
            context.startActivity(Intent(context, NewsActivity::class.java))
        }
    }

    private lateinit var binding: ActivityNewsBinding
    private val viewModel: NewsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
        loadData()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showMainActivity()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = MusicManager.getInstance().isMute
        // viewModel.getProfile()

        if (applicationContext.isMyServiceRunning(
                        MediaPlaybackService::class.java
                )
        ) {
            MusicManager.getInstance().muteMusic()
        }
        viewModel.sendScreenViewEvent(activityName())
    }

    private fun loadData() {
        if (!viewModel.isSlidersLoaded())
            viewModel.getSliders()
    }

    private fun initViews() {
        setupBlurView()

//        val width =
//                resources.displayMetrics.widthPixels - 2 * resources.getDimension(R.dimen.single_slider_margin)
//        val params = binding.slider.layoutParams
//        params.height = (width.roundToInt() / 2.70).roundToInt()
//        binding.slider.layoutParams = params

        val displayWidth = resources.displayMetrics.widthPixels
        val paddingPix = (displayWidth / 3)
        binding.slider.setSlidePadding(paddingPix / 2)

        val width = resources.displayMetrics.widthPixels - paddingPix
        val height = (width / 18) * 9

        val params = binding.slider.layoutParams
        params.height = height
        binding.slider.layoutParams = params

        binding.slider.setOnPageChanged {

        }

        binding.slider.setItemClickListener { _, _, index, _ ->
            handleSliderAction(index)
        }
        binding.slider.setOnViewPagerClicked {
            //nothing
        }

        binding.btnBack.setStoryClickListener {
            showMainActivity()
        }
    }

    private fun setupBlurView() {
        binding.listPageBlurView.setupWith(binding.rootParent)
                .setBlurAlgorithm(RenderScriptBlur(this))
                .setBlurRadius(0.5f)
                .setBlurAutoUpdate(true)
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            hideNoData()
            if (isLoading)
                showLoading()
            else
                hideLoading()
        }

        viewModel.sliders.observe(this) { sliders ->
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


        viewModel.newsListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isSlidersLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> Toaster.error(
                            this,
                            getString(R.string.error_no_story_found_for_this_category)
                    )

                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }
    }

    private fun hideLoading() {
        binding.loading.stop()
    }

    /*private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setIcon(R.drawable.ic_mute_music)
        else
            binding.playMute.setIcon(R.drawable.ic_play_music)
    }*/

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
                                storyStationType = EventManager.StoryStationType.FROM_LIST_ACTIVITY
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

            link.contains(ACTION_FAV_LIST, ignoreCase = true) -> {
                FavouritesActivity.showFaves(this)
            }

            link.contains(ACTION_STORY_LIST, ignoreCase = true) -> {

                dataUri?.let {
                    dataUri.getQueryParameter("tagTreeCode")?.let { tagTreeCode ->
//                        openCategory(
//                                tagTreeCode,
//                                dataUri.getQueryParameter("tagModelName"),
//                                dataUri.getQueryParameter("collectionId")
//                        )
                    }
                }
            }
        }
    }

    private fun handleSliderAction(index: Int) {
        var banner = viewModel.getSelectedSlider(binding.slider.getCurrentPosition())

//        banner?.link =

//            دنباله دار ها با کالکشن آیدی
//            "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/list/&tagTreeCode=63cb7a4125367&tagModelName=&collectionId=98654"

//           دنباله دار ها بدون کالکشن آیدی
//            "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/list/&tagTreeCode=63cb7a4125367&tagModelName=&collectionId="


        //قصه گو ها با اسم قصه گو
//            "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/list/&tagTreeCode=639d6eddeda05&tagModelName=آرش&collectionId="

        //قصه گو ها بدون اسم قصه گو
//            "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/list/&tagTreeCode=639d6eddeda05&tagModelName=&collectionId="


        // بدون سابتگ
//            "https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/list/&tagTreeCode=63cb7aa45030f&tagModelName=&collectionId="


        if (!banner?.link.isNullOrEmpty()) {
            if (banner?.link?.contains(DEEPLINK_DOMAIN) == true) {
                handleDeepLink(banner.link!!, banner.link!!.toUri())
            } else {
                banner?.link?.let { openUrlInBrowser(it) }
            }
        } else if (!banner?.productIds.isNullOrEmpty()) {
            showLoading()
            banner?.productIds?.first()?.toLong()?.let {
                StoryDetailsActivity.showStory(
                        this,
                        it,
                        storyStationType = EventManager.StoryStationType.FROM_LIST_ACTIVITY
                )
            }.also {
                hideLoading()
            }
        }
    }

    private fun showLoading() {
        binding.loading.start()
    }

    private fun showInternetError() {

        binding.storyListNoData.setData(
                R.drawable.bg_error,
                NoData.ErrorType.INTERNET_ERROR,
                R.string.error_no_network_try_again,
                R.string.retry
        ) {
            hideNoData()
            loadData()
        }
        binding.storyListNoData.show()
        viewModel.noDataIsNotVisible = true
    }

    private fun showServerError() {
        binding.storyListNoData.setData(
                R.drawable.bg_error,
                NoData.ErrorType.SERVER_ERROR,
                R.string.error_server_unknown,
                R.string.retry
        ) {
            hideNoData()
            loadData()
        }
        binding.storyListNoData.show()
        viewModel.noDataIsNotVisible = true
    }

    private fun hideNoData() {
        binding.storyListNoData.gone()
        viewModel.noDataIsNotVisible = false
    }
}
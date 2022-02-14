package ir.kidzyland.story.view.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RelativeLayout
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityMainBinding
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.view.widget.StoryImageView
import ir.kidzyland.story.viewmodel.MainViewModel
import ir.kidzyland.story.viewmodel.MainViewModel.Companion.MIN_RAM_REQUIRED


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    // Deep Link Actions
    companion object {
        const val ACTION_BUY_SUBSCRIPTION = "subscription"
        private const val ACTION_OPEN_STORY = "stories"
        private const val ACTION_EDIT_PROFILE = "profile"

    }


    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Logger.d("MainActivity", "RAM in Long = ${this.getDeviceRamSize()}")

/*        if (this.getDeviceRamSize() <= MIN_RAM_REQUIRED && this.isTablet()) {
            binding.bgAnim.stop()
            binding.bgAnim.gone()
        }*/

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
/*        when {
            link.contains(ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }
            link.contains(ACTION_OPEN_STORY, ignoreCase = true) -> {
                dataUri?.getQueryParameter("redirectUrl")?.substringAfterLast('/')?.let {
                    try {
                        SingleStoryActivity.showStory(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SingleStoryActivity.showStory(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                ProfileActivity.showProfile(this)
            }
        }*/
    }


    override fun onStart() {
        super.onStart()
        viewModel.playMainIntro(this)

    }

    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
        viewModel.isMute.value?.let {
            changeStateOfBgSongImage(it)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopMainInto()
    }


    private fun initView() {
        // toggle bg song
        binding.playMute.setStoryClickListener {
            viewModel.toggleMainIntro()
        }


        binding.btnStoryList.setStoryClickListener {
            startActivity(Intent(this, StoryListActivity::class.java))
        }

        binding.btnFavList.setStoryClickListener {
            //TODO
        }


    }

    private fun initObservers() {
        viewModel.stories.observe(this) { stories ->
            if (viewModel.isStoriesLoaded()) {
                Logger.d("MainActivity", "width = ${binding.bgParent.width}")
                Logger.d("MainActivity", "height = ${binding.bgParent.height}")
                definePositions()
                stories.forEachIndexed { index, story ->
                    val storyItem =
                        StoryImageView(this, story, viewModel.positions[index]) { story ->
                            DialogManager.showStoryDetailsDialog(this, story)
                        }
                    // FIXME : define layout params once, outside foreach loop
                    val params = RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT
                    )
                    // FIXME : each story view has its own position, is it really necessary ??
                    params.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE)
                    params.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE)
                    binding.storiesParent.addView(storyItem, params)
                }

                if (binding.storiesParent.isFade())
                    YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.storiesParent)
            }
        }

        viewModel.loading.observe(this) { isLoading ->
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

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                binding.btnProfile.setStoryClickListener {
                    showLoginActivity(true)
                }
            } else {
                binding.btnProfile.setStoryClickListener {
                    //TODO
                    //ProfileActivity.showProfile(this)
                }
            }
        }

        /*     viewModel.noConnectionError.observe(this) { noConnection ->
                 if (noConnection) {
                     if (!viewModel.isHomeDataLoaded())
                         homeNoData.show()
                 } else {
                     // hide noData
                     homeNoData.hide()
                 }
             }*/


        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

    }

    // FIXME : create static function in the SToryPosition class and return List<StoryPosition>
    private fun definePositions() {
        val xRatio = (binding.bgParent.width.toFloat() / 3700)
        val yRatio = binding.bgParent.height.toFloat() / 360
        viewModel.positions.add(StoryPosition(178f * xRatio, 97f * yRatio))
        viewModel.positions.add(StoryPosition(286f * xRatio, 36f * yRatio))
        viewModel.positions.add(StoryPosition(277f * xRatio, 214f * yRatio))
        viewModel.positions.add(StoryPosition(443f * xRatio, 264f * yRatio))
        viewModel.positions.add(StoryPosition(457f * xRatio, 161f * yRatio))
        viewModel.positions.add(StoryPosition(636f * xRatio, 29f * yRatio))
        viewModel.positions.add(StoryPosition(712f * xRatio, 120f * yRatio))
        viewModel.positions.add(StoryPosition(867f * xRatio, 140f * yRatio))
        viewModel.positions.add(StoryPosition(986f * xRatio, 221f * yRatio))
        viewModel.positions.add(StoryPosition(1133f * xRatio, 245f * yRatio))
        viewModel.positions.add(StoryPosition(1215f * xRatio, 62f * yRatio))
        viewModel.positions.add(StoryPosition(1384f * xRatio, 44f * yRatio))
        viewModel.positions.add(StoryPosition(1496f * xRatio, 67f * yRatio))
        viewModel.positions.add(StoryPosition(1526f * xRatio, 180f * yRatio))
        viewModel.positions.add(StoryPosition(1631f * xRatio, 78f * yRatio))
        viewModel.positions.add(StoryPosition(1730f * xRatio, 256f * yRatio))
        viewModel.positions.add(StoryPosition(1864f * xRatio, 258f * yRatio))
        viewModel.positions.add(StoryPosition(1925f * xRatio, 84f * yRatio))
        viewModel.positions.add(StoryPosition(1965f * xRatio, 194f * yRatio))
        viewModel.positions.add(StoryPosition(2073f * xRatio, 98f * yRatio))
        viewModel.positions.add(StoryPosition(2157f * xRatio, 267f * yRatio))
        viewModel.positions.add(StoryPosition(2228f * xRatio, 171f * yRatio))
        viewModel.positions.add(StoryPosition(2333f * xRatio, 82f * yRatio))
        viewModel.positions.add(StoryPosition(2539f * xRatio, 144f * yRatio))
        viewModel.positions.add(StoryPosition(2599f * xRatio, 231f * yRatio))
        viewModel.positions.add(StoryPosition(2712f * xRatio, 156f * yRatio))
        viewModel.positions.add(StoryPosition(2826f * xRatio, 181f * yRatio))
        viewModel.positions.add(StoryPosition(2958f * xRatio, 162f * yRatio))
        viewModel.positions.add(StoryPosition(2984f * xRatio, 54f * yRatio))
        viewModel.positions.add(StoryPosition(3065f * xRatio, 204f * yRatio))
        viewModel.positions.add(StoryPosition(3305f * xRatio, 42f * yRatio))
        viewModel.positions.add(StoryPosition(3314f * xRatio, 262f * yRatio))
        viewModel.positions.add(StoryPosition(3336f * xRatio, 166f * yRatio))
        viewModel.positions.add(StoryPosition(3425f * xRatio, 90f * yRatio))
        viewModel.positions.add(StoryPosition(3592f * xRatio, 96f * yRatio))
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setImageResource(R.drawable.ic_mute_music)
        else
            binding.playMute.setImageResource(R.drawable.ic_play_music)
    }

}
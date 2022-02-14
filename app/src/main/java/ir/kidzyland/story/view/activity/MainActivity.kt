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
import ir.kidzyland.story.util.MusicManager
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
        viewModel.isMute.value = MusicManager.getInstance().isMute
        viewModel.getProfile()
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
                            DialogManager.showStoryDetailsDialog(this, story, viewModel.isLoggedIn())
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
        viewModel.positions.add(StoryPosition(184f * xRatio, 81f * yRatio))
        viewModel.positions.add(StoryPosition(276f * xRatio, 255f * yRatio))
        viewModel.positions.add(StoryPosition(354f * xRatio, 142f * yRatio))
        viewModel.positions.add(StoryPosition(423f * xRatio, 263f * yRatio))
        viewModel.positions.add(StoryPosition(493f * xRatio, 168f * yRatio))
        viewModel.positions.add(StoryPosition(632f * xRatio, 74f * yRatio))
        viewModel.positions.add(StoryPosition(735f * xRatio, 122f * yRatio))
        viewModel.positions.add(StoryPosition(860f * xRatio, 152f * yRatio))
        viewModel.positions.add(StoryPosition(991f * xRatio, 266f * yRatio))
        viewModel.positions.add(StoryPosition(1120f * xRatio, 203f * yRatio))
        viewModel.positions.add(StoryPosition(1158f * xRatio, 75f * yRatio))
        viewModel.positions.add(StoryPosition(1410f * xRatio, 67f * yRatio))
        viewModel.positions.add(StoryPosition(1455f * xRatio, 170f * yRatio))
        viewModel.positions.add(StoryPosition(1589f * xRatio, 173f * yRatio))
        viewModel.positions.add(StoryPosition(1648f * xRatio, 74f * yRatio))
        viewModel.positions.add(StoryPosition(1711f * xRatio, 263f * yRatio))
        viewModel.positions.add(StoryPosition(1865f * xRatio, 257f * yRatio))
        viewModel.positions.add(StoryPosition(1925f * xRatio, 82f * yRatio))
        viewModel.positions.add(StoryPosition(1964f * xRatio, 193f * yRatio))
        viewModel.positions.add(StoryPosition(2072f * xRatio, 100f * yRatio))
        viewModel.positions.add(StoryPosition(2157f * xRatio, 267f * yRatio))
        viewModel.positions.add(StoryPosition(2202f * xRatio, 166f * yRatio))
        viewModel.positions.add(StoryPosition(2324f * xRatio, 95f * yRatio))
        viewModel.positions.add(StoryPosition(2535f * xRatio, 137f * yRatio))
        viewModel.positions.add(StoryPosition(2558f * xRatio, 244f * yRatio))
        viewModel.positions.add(StoryPosition(2700f * xRatio, 180f * yRatio))
        viewModel.positions.add(StoryPosition(2825f * xRatio, 190f * yRatio))
        viewModel.positions.add(StoryPosition(2856f * xRatio, 81f * yRatio))
        viewModel.positions.add(StoryPosition(2978f * xRatio, 71f * yRatio))
        viewModel.positions.add(StoryPosition(3070f * xRatio, 204f * yRatio))
        viewModel.positions.add(StoryPosition(3280f * xRatio, 275f * yRatio))
        viewModel.positions.add(StoryPosition(3315f * xRatio, 75f * yRatio))
        viewModel.positions.add(StoryPosition(3331f * xRatio, 181f * yRatio))
        viewModel.positions.add(StoryPosition(3469f * xRatio, 76f * yRatio))
        viewModel.positions.add(StoryPosition(3591f * xRatio, 95f * yRatio))
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setImageResource(R.drawable.ic_mute_music)
        else
            binding.playMute.setImageResource(R.drawable.ic_play_music)
    }

}
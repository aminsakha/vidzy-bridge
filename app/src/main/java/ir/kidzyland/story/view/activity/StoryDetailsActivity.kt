package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryDetailsBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCorners
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.sharePost
import ir.kidzyland.story.viewmodel.StoryDetailsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StoryDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityStoryDetailsBinding
    private val viewModel: StoryDetailsViewModel by viewModels()

    companion object {
        private const val EXTRA_STORY = "extra_story"
        fun showStory(context: Context, story: StoryModel) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY, story)
            context.startActivity(intent)
        }

    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntent()
        initView()
        initObservers()

    }

    override fun onResume() {
        super.onResume()
    }


    private fun initObservers() {
        viewModel.story.observe(this) { story ->

        }
    }

    private fun initView() {
        initOpenStoryButton()

        lifecycleScope.launch {
            MusicManager.getInstance().playStoryTitle(viewModel.story.value?.audioTitle)
        }

        //FIXME : could use binding.apply {
        //  storyTitle.text = viewModel.story.value?.persianName
        // .
        // .
        // }
        binding.storyTitle.text = viewModel.story.value?.persianName
        binding.storyImage.loadImageWithRoundedCorners(
            viewModel.story.value?.coverImage,
            resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
        )

        binding.btnOpenStory.setStoryClickListener {
            if (viewModel.isLoggedIn())
                viewModel.story.value?.let { story ->
                    SingleStoryActivity.playStory(context = this, story)
                }
            else
                showLoginActivity(true)
            MusicManager.getInstance().stopStoryTitleSound()
        }

        binding.btnFavStory.setStoryClickListener {

        }

        binding.btnShareStory.setStoryClickListener {
            binding.btnShareStory.setStoryClickListener {
                sharePost(
                    getString(R.string.story_share_description, viewModel.story.value?.persianName)
                            + "\r\n"
                            + shareUrl()
                )
            }
        }


        binding.btnCloseDialog.setStoryClickListener {
            finish()
        }


    }

    private fun initOpenStoryButton() {
        if (viewModel.isLoggedIn()) {
            binding.btnOpenStoryParent.setBackgroundResource(R.drawable.bg_open_story_button)
            binding.btnOpenStory.setImageResource(R.drawable.ic_play_story)
        } else {
            binding.btnOpenStoryParent.setBackgroundResource(R.drawable.bg_open_story_button_white)
            binding.btnOpenStory.setImageResource(R.drawable.ic_log_in)
        }
    }

    private fun handleIntent() {
        viewModel.story.value = intent.extras?.getParcelable(EXTRA_STORY)
    }


    // FIXME : both links are the same, no need to separate
    private fun shareUrl(): String {
        return if (BuildConfig.FLAVOR == "bazaar")
            getString(R.string.story_deep_link_url) + viewModel.story.value?.id
        else
            getString(R.string.story_deep_link_url) + viewModel.story.value?.id

    }

}
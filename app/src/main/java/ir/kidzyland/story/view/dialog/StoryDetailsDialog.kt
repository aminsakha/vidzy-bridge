package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.DialogStoryDetailsBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.activity.SingleStoryActivity
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCorners
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.sharePost
import kotlinx.coroutines.delay

class StoryDetailsDialog : BaseDialog() {

    private var storyModel: StoryModel? = null
    private lateinit var binding: DialogStoryDetailsBinding

    fun setValues(storyModel: StoryModel): StoryDetailsDialog {
        this.storyModel = storyModel
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogStoryDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.storyTitle.text = storyModel?.persianName
        binding.storyImage.loadImageWithRoundedCorners(
            storyModel?.coverImage,
            requireContext().resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
        )

        binding.btnOpenStory.setStoryClickListener {
            storyModel?.let { story ->
                SingleStoryActivity.playStory(requireContext(), story)
            }
        }

        binding.btnFavStory.setStoryClickListener {

        }

        binding.btnShareStory.setStoryClickListener {
            activity?.sharePost(
                getString(R.string.story_share_description, storyModel?.persianName)
                        + "\r\n"
                        + shareUrl()
            )
        }


        binding.btnCloseDialog.setStoryClickListener {
            dismiss()
        }

        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
            } catch (e: Exception) {
            }
        }, 500)


    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launchWhenCreated {
            delay(500)
            MusicManager.getInstance().playStoryTitle(storyModel?.audioTitle)
        }
    }

    private fun shareUrl(): String {
        return if (BuildConfig.FLAVOR == "bazaar")
            getString(R.string.story_deep_link_url) + storyModel?.id
        else
            getString(R.string.story_deep_link_url) + storyModel?.id

    }

}
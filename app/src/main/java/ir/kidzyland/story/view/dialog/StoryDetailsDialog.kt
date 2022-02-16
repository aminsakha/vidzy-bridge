package ir.kidzyland.story.view.dialog

import android.content.Intent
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
import ir.kidzyland.story.view.activity.LoginActivity
import ir.kidzyland.story.view.activity.SingleStoryActivity
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCorners
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.sharePost
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StoryDetailsDialog : BaseDialog() {

    private var storyModel: StoryModel? = null
    private var isLogin: Boolean = false
    private lateinit var binding: DialogStoryDetailsBinding

    fun setValues(storyModel: StoryModel, isLogin: Boolean): StoryDetailsDialog {
        this.storyModel = storyModel
        this.isLogin = isLogin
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
        initView()
    }

    private fun initView() {
        initOpenStoryButton()

        lifecycleScope.launch {
            MusicManager.getInstance().playStoryTitle(storyModel?.audioTitle)
        }

        binding.storyTitle.text = storyModel?.persianName
        binding.storyImage.loadImageWithRoundedCorners(
            storyModel?.coverImage,
            requireContext().resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
        )

        binding.btnOpenStory.setStoryClickListener {
            storyModel?.let { story ->
                if (isLogin)
                    SingleStoryActivity.playStory(requireContext(), story)
                else
                    showLoginActivity(true, finish = true)
                MusicManager.getInstance().stopStoryTitleSound()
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

    private fun initOpenStoryButton() {
        if (isLogin) {
            binding.btnOpenStoryParent.setBackgroundResource(R.drawable.bg_open_story_button)
            binding.btnOpenStory.setImageResource(R.drawable.ic_play_story)
        } else {
            binding.btnOpenStoryParent.setBackgroundResource(R.drawable.bg_open_story_button_white)
            binding.btnOpenStory.setImageResource(R.drawable.ic_log_in)
        }
    }

    override fun onResume() {
        super.onResume()

    }

    private fun shareUrl(): String {
        return if (BuildConfig.FLAVOR == "bazaar")
            getString(R.string.story_deep_link_url) + storyModel?.id
        else
            getString(R.string.story_deep_link_url) + storyModel?.id

    }

    private fun showLoginActivity(showToast: Boolean = true, finish: Boolean = false) {
        lifecycleScope.launch {
            if (showToast) {
                Toaster.message(requireContext(), R.string.error_not_login)
                delay(1500)
            }
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            if (finish)
                dismiss()
        }
    }

}
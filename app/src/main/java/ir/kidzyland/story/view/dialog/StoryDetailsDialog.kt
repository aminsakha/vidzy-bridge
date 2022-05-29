package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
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
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLarge
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.sharePost
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder

class StoryDetailsDialog : BaseDialog() {

    private lateinit var onFavClick: (Long) -> Unit
    private lateinit var onShareClick: (Long, String) -> Unit
    private lateinit var onOpenClick: (Long, String) -> Unit
    private var isFav: Boolean = false
    private var storyModel: StoryModel? = null
    private var isLogin: Boolean = false
    private lateinit var binding: DialogStoryDetailsBinding

    fun setValues(
        storyModel: StoryModel,
        isFav: Boolean,
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onOpenClick: (Long, String) -> Unit,
        isLogin: Boolean
    ): StoryDetailsDialog {
        this.storyModel = storyModel
        this.isLogin = isLogin
        this.isFav = isFav
        this.onFavClick = onFavClick
        this.onShareClick = onShareClick
        this.onOpenClick = onOpenClick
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

        CoroutineScope(Dispatchers.IO).launch {
            delay(500)
            MusicManager.getInstance().playStoryTitle(storyModel?.audioTitle)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        DialogManager.storyDetailsDialog = null
    }

    private fun initView() {
        initOpenStoryButton()
        binding.apply {
            if (isFav)
                btnFavStory.setImageResource(R.drawable.ic_fav_star)
            else
                btnFavStory.setImageResource(R.drawable.ic_fav)

            storyTitle.text = storyModel?.persianName
            storyImage.loadImageWithRoundedCornersLarge(
                createImageUrlFromHash(storyModel?.previewImage),
                requireContext().resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
            )

            btnOpenStory.setStoryClickListener {
                storyModel?.let { story ->
                    if (isLogin) {
                        onOpenClick(story.entityId, story.persianName.toString())
                        SingleStoryActivity.playStory(requireContext(), story)
                    } else
                        showLoginActivity(
                            true,
                            finish = true,
                            notLoginText = getString(R.string.error_not_login_open_story)
                        )
                    lifecycleScope.launch {
                        MusicManager.getInstance().stopStoryTitleSound()
                    }
                }
            }

            btnFavStory.setStoryClickListener {
                if (isLogin) {
                    storyModel?.id?.let {
                        onFavClick(it)
                        toggleFav()
                    }
                } else {
                    showLoginActivity(true)
                }
            }

            btnShareStory.setStoryClickListener {
                storyModel?.let {
                    onShareClick(it.entityId, it.persianName.toString())
                }
                activity?.sharePost(
                    getString(R.string.story_share_description, storyModel?.persianName)
                            + "\r\n"
                            + shareUrl()
                )
            }


            btnCloseDialog.setStoryClickListener {
                dismiss()
            }

            dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
                } catch (e: Exception) {
                }
            }, 500)

        }
    }

    private fun toggleFav() {
        isFav = if (isFav) {
            binding.btnFavStory.setImageResource(R.drawable.ic_fav)
            false
        } else {
            binding.btnFavStory.setImageResource(R.drawable.ic_fav_star)
            true
        }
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

    override fun onPause() {
        super.onPause()
        lifecycleScope.launch {
            MusicManager.getInstance().stopStoryTitleSound()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        MusicManager.getInstance().resumeMusic()
    }

    private fun shareUrl(): String {
        val marketUrl: String = URLEncoder.encode("https://kidzy.land/parandeh", "utf-8")
        return if (BuildConfig.DEBUG)
            getString(
                R.string.story_deep_link_url_debug,
                marketUrl
            ) + storyModel?.entityId
        else
            getString(
                R.string.story_deep_link_url,
                marketUrl
            ) + storyModel?.entityId
    }

    private fun showLoginActivity(
        showToast: Boolean = true,
        finish: Boolean = false,
        notLoginText: String = this.getString(R.string.error_not_login)
    ) {
        lifecycleScope.launch {
            if (showToast) {
                Toaster.message(requireContext(), notLoginText)
                delay(1500)
            }
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            if (finish)
                dismiss()
        }
    }

}
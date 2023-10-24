package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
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

    private var onFavClick: ((Long) -> Unit)? = null
    private var onShareClick: ((Long, String) -> Unit)? = null
    private var onOpenClick: ((Long, String) -> Unit)? = null
    private var isFav: Boolean = false
    private var isDownloaded: Boolean = false
    private var storyModel: StoryModel? = null
    private var isLogin: Boolean = false
    private lateinit var binding: DialogStoryDetailsBinding
    private var playTitleOnce: Boolean = false
    private var closeDialogWhenClickOutside: Boolean = false

    fun setValues(
        storyModel: StoryModel,
        isFav: Boolean,
        isDownloaded: Boolean,
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onOpenClick: (Long, String) -> Unit,
        isLogin: Boolean,
        closeDialogWhenClickOutside: Boolean
    ): StoryDetailsDialog {
        this.storyModel = storyModel
        this.isLogin = isLogin
        this.isFav = isFav
        this.isDownloaded = isDownloaded
        this.onFavClick = onFavClick
        this.onShareClick = onShareClick
        this.onOpenClick = onOpenClick
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside

        return this
    }

    private var btnOpenStoryClicked = false
    private val TIME_CLICK_DELAY: Long = 500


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

    override fun onResume() {
        super.onResume()

        if (!playTitleOnce) {
            playTitleOnce = true
            CoroutineScope(Dispatchers.IO).launch {
                delay(500)
                MusicManager.getInstance().playStoryTitle(
                    context, storyModel?.audioTitle, isDownloaded
                )
            }
        }
    }


    private fun initView() {
        initOpenStoryButton()
        binding.apply {
            if (isFav)
                btnFavStory.setIcon(R.drawable.ic_fav_star)
            else
                btnFavStory.setIcon(R.drawable.ic_fav)

            if (isDownloaded)
                tagDownloaded.visibility = VISIBLE
            else
                tagDownloaded.visibility = INVISIBLE

            storyTitle.text = storyModel?.persianName
            storyImage.loadImageWithRoundedCornersLarge(
                createImageUrlFromHash(storyModel?.previewImage),
                resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
            )

            btnOpenStory.setStoryClickListener {
                if (!btnOpenStoryClicked) {
                    btnOpenStoryClicked = true

                    storyModel?.let { story ->
                        onOpenClick?.invoke(story.entityId, story.persianName.toString())
                        if (isLogin) {
                            SingleStoryActivity.playStory(activity, story)
                        } else
                            showLoginActivity(
                                true,
                                finish = true,
                                notLoginText = getString(R.string.error_not_login_open_story)
                            )
                        lifecycleScope.launch {
                            MusicManager.getInstance().stopStoryTitleSound(false)
                        }
                        lifecycleScope.launch {
                            delay(TIME_CLICK_DELAY)
                            btnOpenStoryClicked = false
                        }
                    }
                }
            }

            btnFavStory.setStoryClickListener {
                if (isLogin) {
                    storyModel?.id?.let {
                        onFavClick?.invoke(it)
                        toggleFav()
                    }
                } else {
                    showLoginActivity(showToast = true, finish = true)
                }
            }

            btnShareStory.setStoryClickListener {
                storyModel?.let {
                    onShareClick?.invoke(it.entityId, it.persianName.toString())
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

            dialogParent.setOnClickListener {
                if (closeDialogWhenClickOutside)
                    dismiss()
            }

            dialogContent.setOnClickListener {

            }

            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
            } catch (e: Exception) {
            }


        }
    }

    private fun toggleFav() {
        isFav = if (isFav) {
            binding.btnFavStory.setIcon(R.drawable.ic_fav)
            false
        } else {
            binding.btnFavStory.setIcon(R.drawable.ic_fav_star)
            true
        }
    }

    private fun initOpenStoryButton() {
        binding.bgOpenStory.setImageResource(R.drawable.bg_open_story_button)
        binding.btnOpenStory.setIcon(R.drawable.ic_play_story)
    }

    override fun onPause() {
        super.onPause()
        lifecycleScope.launch {
            MusicManager.getInstance().stopStoryTitleSound(true)
        }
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
        notLoginText: String = getString(R.string.error_not_login)
    ) {

        lifecycleScope.launch {
            activity?.let {
                if (showToast) {
                    Toaster.message(it, notLoginText)
                    delay(1500)
                }
                LoginActivity.openActivityWithStoryInfo(it, storyModel!!)
                if (finish)
                    dismiss()
            }
        }
    }

}
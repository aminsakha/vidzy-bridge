package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.graphics.Outline
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import com.airbnb.lottie.LottieAnimationView
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player.Listener
import com.google.android.exoplayer2.Player.STATE_ENDED
import com.google.android.exoplayer2.Player.STATE_READY
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
import com.google.android.exoplayer2.ui.PlayerView
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogPromotionBinding
import ir.vidzy.app.model.PromotionUiModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadGif
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.model.BannerType


class PromotionDialog : BaseDialog() {

    private var promotionUiModel: PromotionUiModel? = null
    private lateinit var onDismiss: () -> Unit
    private lateinit var onEndPromotionBanner: () -> Unit
    private lateinit var onOpenLink: (String?) -> Unit

    private var exoPlayer: SimpleExoPlayer? = null

    private val params = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    )

    lateinit var binding: DialogPromotionBinding

    fun setValues(
        promotionUiModel: PromotionUiModel,
        onOpenLink: (String?) -> Unit,
        onDismiss: () -> Unit,
        onEndPromotionBanner: () -> Unit,
    ): PromotionDialog {
        this.promotionUiModel = promotionUiModel
        this.onOpenLink = onOpenLink
        this.onDismiss = onDismiss
        this.onEndPromotionBanner = onEndPromotionBanner
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogPromotionBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        exoPlayer?.play()

    }

    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showDialog(binding.dialogParent)

        //set values
        initViews()

    }

    private fun initViews() {

        binding.promotionContent.setVidzyClickListener {
            if (::onOpenLink.isInitialized) {
                onOpenLink(promotionUiModel?.link)
            }
            dismiss()
        }

        binding.promotionTitle.text = promotionUiModel?.title

        binding.btnClose.setVidzyClickListener { dismiss() }

        when (promotionUiModel?.type) {
            BannerType.IMAGE -> addImageViewAndLoadImage()
            BannerType.GIF -> addGifImageViewAndLoadGif()
            BannerType.VIDEO -> addExoPlayerAndLoadVideo()
            BannerType.LOTTIE -> addLottieViewAndLoadAnimation()
            else -> {}
        }
    }

    private fun addImageViewAndLoadImage() {
        val imageView = ImageView(binding.promotionContent.context)
        imageView.layoutParams = params
        binding.promotionContent.addView(imageView)
        imageView.loadImageWithRoundedCorners(
            promotionUiModel?.hash,
            0
        )
    }

    private fun addGifImageViewAndLoadGif() {
        val imageView = ImageView(binding.promotionContent.context)
        imageView.layoutParams = params
        binding.promotionContent.addView(imageView)
        imageView.loadGif(
            promotionUiModel?.hash,
            resources.getDimensionPixelOffset(R.dimen.dialog_corner_radius)
        )
    }

    private fun addExoPlayerAndLoadVideo() {
        MusicManager.getInstance().muteMusic()
        val playerView = PlayerView(binding.promotionContent.context)
        binding.dataLoading.show()
        playerView.layoutParams = params
        playerView.resizeMode = RESIZE_MODE_FILL
        /*        playerView.outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: Outline) {
                        outline.setRoundRect(
                            0,
                            0,
                            view.width,
                            view.height,
                            resources.getDimensionPixelOffset(R.dimen.dialog_corner_radius).toFloat()
                        )
                    }
                }*/
        playerView.clipToOutline = true
        binding.promotionContent.addView(playerView)
        val mediaItem: MediaItem =
            MediaItem.fromUri(RuntimeConfig.env.videoBaseUrl + promotionUiModel?.hash)
        exoPlayer = SimpleExoPlayer.Builder(binding.promotionContent.context).build()
        exoPlayer?.addListener(object : Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                if (playbackState == STATE_READY) {
                    Logger.d("promotion", "state is : STATE_READY")
                    binding.dataLoading.gone()
                }
                if (playbackState == STATE_ENDED) {
                    if (::onEndPromotionBanner.isInitialized)
                        onEndPromotionBanner()
                    try {
                        dismiss()
                    } catch (e: Exception) {
                        Logger.d(e.message.toString())
                    }
                }
            }
        })
        playerView.player = exoPlayer
        exoPlayer!!.setMediaItem(mediaItem)
        exoPlayer!!.prepare()
        exoPlayer!!.playWhenReady = true
        playerView.hideController()
        playerView.controllerAutoShow = false
        playerView.useController = false

        playerView.setOnClickListener {
            if (::onOpenLink.isInitialized) {
                onOpenLink(promotionUiModel?.link)
            }
            dismiss()
        }
    }

    private fun addLottieViewAndLoadAnimation() {
        val lottieView = LottieAnimationView(binding.promotionContent.context)
        lottieView.layoutParams = params
        lottieView.scaleType = ImageView.ScaleType.CENTER_CROP
        lottieView.repeatCount = 0
        lottieView.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(
                    0,
                    0,
                    view.width,
                    view.height,
                    resources.getDimensionPixelOffset(R.dimen.dialog_corner_radius).toFloat()
                )
            }
        }
        lottieView.clipToOutline = true
        binding.promotionContent.addView(lottieView)
        lottieView.setAnimationFromUrl(RuntimeConfig.env.videoBaseUrl + promotionUiModel?.hash)
        lottieView.playAnimation()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        try {
            exoPlayer?.pause()
            exoPlayer?.release()
            onDismiss()
        } catch (e: Exception) {
            Logger.d(Log.getStackTraceString(e))
        }
    }

}

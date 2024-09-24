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
import androidx.lifecycle.lifecycleScope
import com.airbnb.lottie.LottieAnimationView
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player.Listener
import com.google.android.exoplayer2.Player.STATE_ENDED
import com.google.android.exoplayer2.Player.STATE_READY
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
import com.google.android.exoplayer2.ui.PlayerView
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogPromotionBinding
import ir.vidzy.app.model.PromotionModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadGif
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.show
import ir.vidzy.domain.model.PromotionType
import kotlin.math.roundToInt


class PromotionDialog : BaseDialog() {

    private var promotionModel: PromotionModel? = null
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
        promotionModel: PromotionModel,
        onOpenLink: (String?) -> Unit,
        onDismiss: () -> Unit,
        onEndPromotionBanner: () -> Unit,
    ): PromotionDialog {
        this.promotionModel = promotionModel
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

        //set values
        initViews()

        try {
            binding.dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }, 500)
        } catch (e: Exception) {
            Logger.e(e)
        }
    }

    private fun initViews() {

        binding.promotionContent.setTvFocusableChange()
        binding.promotionContent.setOnClickListener {
            if (::onOpenLink.isInitialized) {
                onOpenLink(promotionModel?.link)
            }
            dismiss()
        }

        binding.btnClose.setTvFocusableChange()
        binding.btnClose.setOnClickListener { dismiss() }

        when (promotionModel?.type) {
            PromotionType.IMAGE -> addImageViewAndLoadImage()
            PromotionType.GIF -> addGifImageViewAndLoadGif()
            PromotionType.VIDEO -> addExoPlayerAndLoadVideo()
            PromotionType.LOTTIE -> addLottieViewAndLoadAnimation()
            else->{}
        }


        // create responsive dialog
        val width =
            resources.displayMetrics.widthPixels - 2 * resources.getDimension(R.dimen.margin_padding_promotion)
        val params = binding.promotionContent.layoutParams
        params.width = width.roundToInt()
        params.height = width.roundToInt() / 2
        binding.promotionContent.layoutParams = params
    }

    private fun addImageViewAndLoadImage() {
        val imageView = ImageView(binding.promotionContent.context)
        imageView.layoutParams = params
        binding.promotionContent.addView(imageView)
        imageView.loadImageWithRoundedCorners(
            promotionModel?.hash,
            resources.getDimensionPixelOffset(R.dimen.dialog_corner_radius)
        )
    }

    private fun addGifImageViewAndLoadGif() {
        val imageView = ImageView(binding.promotionContent.context)
        imageView.layoutParams = params
        binding.promotionContent.addView(imageView)
        imageView.loadGif(
            promotionModel?.hash,
            resources.getDimensionPixelOffset(R.dimen.dialog_corner_radius)
        )
    }

    private fun addExoPlayerAndLoadVideo() {
        MusicManager.getInstance().muteMusic()
        val playerView = PlayerView(binding.promotionContent.context)
        binding.dataLoading.show()
        playerView.layoutParams = params
        playerView.resizeMode = RESIZE_MODE_FILL
        playerView.outlineProvider = object : ViewOutlineProvider() {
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
        playerView.clipToOutline = true
        binding.promotionContent.addView(playerView)
        val mediaItem: MediaItem =
            MediaItem.fromUri(BuildConfig.VIDEO_BASE_URL + promotionModel?.hash)
        exoPlayer = SimpleExoPlayer.Builder(binding.promotionContent.context).build()
        exoPlayer?.addListener(object : Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                if (playbackState == STATE_READY) {
                    Logger.d("promotion", "state is : STATE_READY")
                    binding.dataLoading.gone()
                }
                if (playbackState== STATE_ENDED)
                    if (::onEndPromotionBanner.isInitialized)
                        onEndPromotionBanner()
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
                onOpenLink(promotionModel?.link)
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
        lottieView.setAnimationFromUrl(BuildConfig.VIDEO_BASE_URL + promotionModel?.hash)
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
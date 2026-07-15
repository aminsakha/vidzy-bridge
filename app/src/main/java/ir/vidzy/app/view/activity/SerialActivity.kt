package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySerialBinding
import ir.vidzy.app.feature.videoslist.GridVideoListActivity
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isFade
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.start
import ir.vidzy.app.view.adapter.SerialAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.SerialViewModel
import koleton.api.hideSkeleton
import koleton.api.loadSkeleton

@AndroidEntryPoint
class SerialActivity : BaseActivity() {

    companion object {

        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        private const val EXTRA_SERIAL_MODEL = "serial_model_extra"
        private const val EXTRA_SERIAL_NAME = "serial_name_extra"

        fun showSerial(context: Context, serial: VideoUiModel) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_MODEL, serial)
            context.startActivity(intent)
        }

        fun showSerial(context: Context, serialId: Long) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            context.startActivity(intent)
        }

        fun showSerial(context: Context, serialId: Long, serialName: String) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            intent.putExtra(EXTRA_SERIAL_NAME, serialName)
            context.startActivity(intent)
        }
    }

    private val viewModel: SerialViewModel by viewModels()

    private lateinit var binding: ActivitySerialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySerialBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        handleIntent()
        initViews()
        initObservers()
    }

    private fun handleIntent() {
        val serial: VideoUiModel? = intent.extras?.getParcelable(EXTRA_SERIAL_MODEL)
        viewModel.serial.value = serial
        intent.extras?.let { extras ->
            if (extras.containsKey(EXTRA_SERIAL_ID)) {
                viewModel.setSerialIdAndLoadSeasons(extras.getLong(EXTRA_SERIAL_ID))
                if (viewModel.serial.value?.title.isNullOrBlank())
                    viewModel.getTitle(extras.getLong(EXTRA_SERIAL_ID))
                else {}
            } else {
                serial?.entityId?.let { viewModel.setSerialIdAndLoadSeasons(it) }
            }
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(binding.usageTimerLockView.exitButton, onExitClick = {})

        binding.activityInfoLike.root.loadSkeleton()
        binding.activityInfoDislike.root.loadSkeleton()

        // noData
        binding.seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        if (!viewModel.serial.value?.title.isNullOrBlank()) {
            binding.serialTitleTextView.text = "${viewModel.serial.value}"
        }
        initSeasonList()

        // initCommentList()

        binding.btnBack.setVidzyClickListener { onBackPressed() }

        binding.activityInfoLike?.root?.setVidzyClickListener { viewModel.likeOrRemoveProduct() }

        binding.activityInfoDislike?.root?.setVidzyClickListener {
            viewModel.dislikeOrRemoveProduct()
        }
    }

    private fun initSeasonList() {
        val rowCount = if (isLandscapeDevice()) 2 else 1
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        layoutManager.isAutoMeasureEnabled = true
        binding.seasonList.layoutManager = layoutManager
        binding.seasonList.itemAnimator = DefaultItemAnimator()
        binding.seasonList.adapter =
            SerialAdapter(
                arrayListOf(),
                onClick = { video ->
                    GridVideoListActivity.showSeasonActivity(this, video.id, video.title)
                },
            )
    }

    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.exitButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.isActivityInfoIsLoading.observe(this) {
            if (it) {
                binding.activityInfoLike.root.loadSkeleton()
                binding.activityInfoDislike.root.loadSkeleton()
            } else {
                if (viewModel.isUserActivityDataLoaded()) {
                    binding.activityInfoLike.root.hideSkeleton()
                    binding.activityInfoDislike.root.hideSkeleton()
                    binding.activityInfoLike.root.show()
                    binding.activityInfoDislike.root.show()
                } else {
                    binding.activityInfoLike.root.gone()
                    binding.activityInfoDislike.root.gone()
                }
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }

        viewModel.seasons.observe(this) { seasons ->
            binding.seasonList.adapter?.let {
                (it as SerialAdapter).addAll(seasons)
                binding.serialCountTextView.text =
                    resources.getString(R.string.serial_page_season_count) + seasons.size
            }
        }

        viewModel.videosEmptyState.observe(this) { state ->
            if (!viewModel.isDataLoaded())
                when (state) {
                    EmptyStateCauseUiModel.Internet -> showNoConnectionView()
                    EmptyStateCauseUiModel.Data -> showNoDataView()
                    EmptyStateCauseUiModel.None -> hideEmptyStateView()
                    else -> showNoServerView()
                }
            else hideEmptyStateView()
        }

        viewModel.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        viewModel.serial.observe(this) {
            binding.serialTitleTextView.text = it?.title
            binding.serialImageView.loadImage(it?.image)
            binding.ageRangeTextView.text = " +" + "${it?.ageRange.toString()} "
            if (!it?.description.isNullOrBlank()) {
                binding.serialDescriptionTextView.text = it.description
                binding.serialDescriptionTextView.show()
            } else {
                binding.serialDescriptionTextView.gone()
            }
            binding.ageRangeDescriptionTextView.text =
                getString(R.string.serial_age_rage_description, it?.ageRange.toString())

            // comment feature is deleted
            // commentViewmodel.getAllComments(it.entityId)
        }

        viewModel.activityInfoUiModel.observe(this) { initializeActivityInfo(it) }
    }

    private fun showNoConnectionView() {
        binding.seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_no_network,
            R.string.retry,
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoServerView() {
        binding.seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_server_timeout,
            R.string.retry,
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoDataView() {
        binding.seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        showEmptyStateView()
    }

    private fun showEmptyStateView() {
        if (binding.seasonNoData.isFade()) {
            binding.seasonNoData.show()
            YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.seasonNoData)
        }
    }

    private fun hideEmptyStateView() {
        binding.seasonNoData.fade()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onBackPressed() {
        showMainActivity()
    }

    private fun initializeActivityInfo(activityInfoUiModel: ActivityInfoUiModel) {

        binding.activityInfoLike?.root?.show()
        binding.activityInfoDislike?.root?.show()

        binding.activityInfoLike?.countTextView?.text = activityInfoUiModel.numOfLikes.toString()
        binding.activityInfoDislike?.countTextView?.text =
            activityInfoUiModel.numOfDisLikes.toString()

        binding.activityInfoLike
            ?.iconImageView
            ?.setImageResource(
                if (activityInfoUiModel.liked) R.drawable.ic_like_white
                else R.drawable.ic_like_purple
            )

        binding.activityInfoDislike
            ?.iconImageView
            ?.setImageResource(
                if (activityInfoUiModel.disliked) R.drawable.ic_dislike_white
                else R.drawable.ic_dislike_purple
            )

        binding.likeCelebrationLottie.show()
        binding.likeCelebrationLottie.start()
        binding.likeCelebrationLottie.addAnimatorListener(
            object : AnimatorListener {
                override fun onAnimationStart(p0: Animator) {}

                override fun onAnimationEnd(p0: Animator) {
                    binding.likeCelebrationLottie.gone()
                }

                override fun onAnimationCancel(p0: Animator) {}

                override fun onAnimationRepeat(p0: Animator) {}
            }
        )
    }
}

package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySerialBinding
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.adapter.SerialAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.SerialViewModel


@AndroidEntryPoint
class SerialActivity : BaseActivity() {

    companion object {
        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        private const val EXTRA_SERIAL_MODEL = "serial_model_extra"
        private const val EXTRA_SERIAL_NAME = "serial_name_extra"

        fun showSerial(context: Context, serial: VideoModel) {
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
        requestedOrientation = orientationInitialization()
        binding = ActivitySerialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntent()
        initViews()
        initObservers()
    }

    private fun handleIntent() {
        val serial: VideoModel? = intent.extras?.getParcelable(EXTRA_SERIAL_MODEL)
        viewModel.serial.value = serial
        intent.extras?.let { extras ->
            if (extras.containsKey(EXTRA_SERIAL_ID)) {
                viewModel.setSerialIdAndLoadSeasons(extras.getLong(EXTRA_SERIAL_ID))
                if (viewModel.serial.value?.title.isNullOrBlank())
                    viewModel.getTitle(extras.getLong(EXTRA_SERIAL_ID)) else {
                }
            } else {
                serial?.entityId?.let {
                    viewModel.setSerialIdAndLoadSeasons(it)
                }
            }
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        // noData
        binding.seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        if (!viewModel.serial.value?.title.isNullOrBlank()) {
            binding.serialTitleTextView.text = "${viewModel.serial.value}"
        }
        initSeasonList()

        binding.btnBack.setVidzyClickListener { onBackPressed() }
    }

    private fun initSeasonList() {
        val layoutManager = LinearLayoutManager(this)
        layoutManager.isAutoMeasureEnabled = true
        binding.seasonList.layoutManager = layoutManager
        binding.seasonList.itemAnimator = DefaultItemAnimator()
        binding.seasonList.adapter = SerialAdapter(arrayListOf(), onClick = { video ->
//            viewModel.sendClickOnVideo(video.title, video.type)
            GridVideoListActivity.showSeasonActivity(this, video.id, video.title)
        })
    }

    private fun initEpisodesList(episodes: MutableList<VideoModel>) {
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        binding.seasonList.layoutManager = layoutManager
        binding.seasonList.itemAnimator = DefaultItemAnimator()
        binding.seasonList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_normal)) / rowCount
        binding.seasonList.adapter = GridVideoListAdapter(itemWidth, episodes, onClick = { video ->
            viewModel.sendClickOnVideo(video.title, video.type)
            SingleVideoActivity.showVideo(this, video)
        })
    }

    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
            } else {
                binding.usageTimerLockView.root.gone()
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
                    EmptyStateCause.Internet -> showNoConnectionView()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideEmptyStateView()
                    else -> showNoServerView()
                }
            else
                hideEmptyStateView()
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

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
        }

    }

    private fun showNoConnectionView() {
        binding.seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_no_network,
            R.string.retry
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoServerView() {
        binding.seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_server_timeout,
            R.string.retry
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
}
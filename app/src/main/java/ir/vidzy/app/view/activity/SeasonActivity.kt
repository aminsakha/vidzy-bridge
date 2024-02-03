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
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.adapter.SerialsSeasonAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.SeasonViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_season.*

@AndroidEntryPoint
class SeasonActivity : BaseActivity() {

    companion object {
        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        private const val EXTRA_SEASON_ID = "season_id_extra"
        private const val EXTRA_TITLE = "title_extra"

        fun showSerial(context: Context, serialId: Long, title: String) {
            val intent = Intent(context, SeasonActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            intent.putExtra(EXTRA_TITLE, title)
            context.startActivity(intent)
        }

        fun showSerial(context: Context, serialId: Long) {
            val intent = Intent(context, SeasonActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            context.startActivity(intent)
        }


        fun showSeason(context: Context, seasonId: Long, title: String) {
            val intent = Intent(context, SeasonActivity::class.java)
            intent.putExtra(EXTRA_SEASON_ID, seasonId)
            intent.putExtra(EXTRA_TITLE, title)
            context.startActivity(intent)
        }

        fun showSeason(context: Context, seasonId: Long) {
            val intent = Intent(context, SeasonActivity::class.java)
            intent.putExtra(EXTRA_SEASON_ID, seasonId)
            context.startActivity(intent)
        }
    }

    private val viewModel: SeasonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_season)

        handleIntent()
        initViews()
        initObservers()
    }

    private fun handleIntent() {
        viewModel.title.value = intent.extras?.getString(EXTRA_TITLE)
        intent.extras?.let { extras ->
            if (extras.containsKey(EXTRA_SERIAL_ID)) {
                viewModel.setSerialIdAndLoadSeasons(extras.getLong(EXTRA_SERIAL_ID))
                if (viewModel.title.value.isNullOrBlank())
                    viewModel.getTitle(extras.getLong(EXTRA_SERIAL_ID))
            } else if (extras.containsKey(EXTRA_SEASON_ID)) {
                viewModel.setSeasonIdAndLoadSeasons(extras.getLong(EXTRA_SEASON_ID))
                if (viewModel.title.value.isNullOrBlank())
                    viewModel.getTitle(extras.getLong(EXTRA_SEASON_ID))
            }
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        // noData
        seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        if (!viewModel.title.value.isNullOrBlank()) {
            txtTitle.text = ". ${viewModel.title.value}"
        }
        initSeasonList()

        btnBack.setVidzyClickListener { onBackPressed() }
    }

    private fun initSeasonList() {
        val layoutManager = LinearLayoutManager(this)
        seasonList.layoutManager = layoutManager
        seasonList.itemAnimator = DefaultItemAnimator()
        seasonList.setHasFixedSize(true)
        seasonList.adapter = SerialsSeasonAdapter(arrayListOf(), onClick = { video ->
            viewModel.sendClickOnVideo(video.title, video.type)
            SingleVideoActivity.showVideo(this, video)
        })
    }

    private fun initEpisodesList(episodes: MutableList<VideoModel>) {
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        seasonList.layoutManager = layoutManager
        seasonList.itemAnimator = DefaultItemAnimator()
        seasonList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_normal)) / rowCount
        seasonList.adapter = GridVideoListAdapter(itemWidth, episodes, onClick = { video ->
            viewModel.sendClickOnVideo(video.title, video.type)
            SingleVideoActivity.showVideo(this, video)
        }, isSubsActivated = viewModel.isSubscriptionActivated())
    }

    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading)
                seasonLoading.start()
            else
                seasonLoading.stop()
        }

        viewModel.newSeasons.observe(this) { season ->
            seasonList.adapter?.let {
                (it as SerialsSeasonAdapter).apply {
                    add(season)
                    if (viewModel.isSubscriptionActivated())
                        updateSubscriptionStatus()
                }
            }
        }

        viewModel.seasons.observe(this) { seasons ->
            seasonList.adapter?.let {
                (it as SerialsSeasonAdapter).addAll(seasons)
            }
        }

        viewModel.episodes.observe(this) { episodes ->
            initEpisodesList(episodes)
        }

        viewModel.subscriptionActivated.observe(this) { activated ->
            if (activated) {
                seasonList.adapter?.let {
                    if (it is GridVideoListAdapter) {
                        it.updateSubscriptionStatus()
                    } else if (it is SerialsSeasonAdapter) {
                        it.updateSubscriptionStatus()
                    }
                }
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

        viewModel.title.observe(this) {
            txtTitle.text = ". $it"
        }

        viewModel.needToCloseActivity.observe(this) {
            if (it)
                finish()
        }
    }

    private fun showNoConnectionView() {
        seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_no_network,
            R.string.retry
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoServerView() {
        seasonNoData.setData(
            R.drawable.ic_no_connection,
            R.string.error_server_timeout,
            R.string.retry
        ) {
            hideEmptyStateView()
            viewModel.reloadData()
        }
    }

    private fun showNoDataView() {
        seasonNoData.setData(R.drawable.ic_no_video, R.string.season_not_found_error)
        showEmptyStateView()
    }

    private fun showEmptyStateView() {
        if (seasonNoData.isFade()) {
            seasonNoData.show()
            YoYo.with(Techniques.FadeIn).duration(500).playOn(seasonNoData)
        }
    }

    private fun hideEmptyStateView() {
        seasonNoData.fade()
    }

    override fun onResume() {
        super.onResume()
        viewModel.getSubscriptionTimeEnds()
    }

    override fun onBackPressed() {
        showMainActivity()
    }
}
package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.start
import ir.vidzy.app.util.extension.stop
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.view.adapter.SerialsSeasonAdapter
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SeasonViewModel
import kotlinx.android.synthetic.main.activity_seeason.*

@AndroidEntryPoint
class SeasonActivity : BaseActivity() {

    companion object {
        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        private const val EXTRA_SERIAL_TITLE = "serial_title_extra"

        fun showSeason(context: Context, serialId: Long, serialTitle: String) {
            val intent = Intent(context, SeasonActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            intent.putExtra(EXTRA_SERIAL_TITLE, serialTitle)
            context.startActivity(intent)
        }
    }

    private val viewModel: SeasonViewModel by viewModels()
    private var title: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seeason)

        handleIntent()
        initViews()
        initObservers()
    }

    private fun handleIntent() {
        val serialId = intent.extras?.getLong(EXTRA_SERIAL_ID)
        title = intent.extras?.getString(EXTRA_SERIAL_TITLE).toString()
        serialId?.let {
            viewModel.setSerialIdAndLoadSeasons(it)
        } ?: kotlin.run {
            Toaster.error(this, R.string.season_id_failure)
            finish()
        }
    }

    private fun initViews() {
        // noData
        seasonNoData.setData(R.drawable.ic_search, R.string.season_not_found_error)
        title?.let { txtTitle.text = it }
    }

    private fun initSeasonList(seasons: MutableList<SeasonModel>) {
        val layoutManager = LinearLayoutManager(this)
        seasonList.layoutManager = layoutManager
        seasonList.itemAnimator = DefaultItemAnimator()
        seasonList.setHasFixedSize(true)
        seasonList.adapter = SerialsSeasonAdapter(seasons, onClick = { video ->
            SingleVideoActivity.showVideo(this, video)
        })

    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            if (isLoading)
                seasonLoading.start()
            else
                seasonLoading.stop()
        }

        viewModel.seasons.observe(this) { seasons ->
            initSeasonList(seasons)
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                seasonNoData.unFade()
            } else {
                seasonNoData.fade()
            }
        }
    }
}
package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.FreeVideosViewModel
import kotlinx.android.synthetic.main.activity_free_videos.*


@AndroidEntryPoint
class FreeVideosActivity : AppCompatActivity() {


    private val viewModel: FreeVideosViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_free_videos)

        initViews()
        initObservers()

    }

    private fun initViews() {

        viewModel.enterFreeVideosActivity()
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        freeVideosList.layoutManager = layoutManager
        freeVideosList.itemAnimator = DefaultItemAnimator()
        freeVideosList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        freeVideosList.adapter = GridVideoListAdapter(itemWidth, arrayListOf(), onClick = { video ->
            SingleVideoActivity.showVideo(this, video)
        })
        freeVideosList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getFreeVideos()
            }
        })

        btnBack.setVidzyClickListener {
            finish()
        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            freeVideosLoading.changeState(isLoading)
        }

        viewModel.videosUpdated.observe(this) { videos ->
            freeVideosList.adapter?.let { (it as GridVideoListAdapter).addAll(videos) }
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                freeVideosNoData.unFade()
            } else {
                freeVideosNoData.fade()
            }
        }
    }
}
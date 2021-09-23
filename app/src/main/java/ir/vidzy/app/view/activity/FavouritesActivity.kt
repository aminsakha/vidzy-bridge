package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.FavouritesViewModel
import kotlinx.android.synthetic.main.activity_favourites.*

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    private val viewModel: FavouritesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favourites)

        initViews()
        initObservers()
    }

    private fun initViews() {
        // noData
        favouritesNoData.setData(R.drawable.ic_search, R.string.search_not_found_error)

        // search list
        val layoutManager = RtlGridLayoutManager(this, getListsGridSize())
        favouritesList.layoutManager = layoutManager
        favouritesList.itemAnimator = DefaultItemAnimator()
        favouritesList.setHasFixedSize(true)
        favouritesList.adapter = GridVideoListAdapter(arrayListOf(), onClick = { video ->
            SingleVideoActivity.showVideo(this, video)
        })
        favouritesList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getFavouritesList()
            }
        })

        btnBack.setVidzyClickListener {
            finish()
        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            favouritesLoading.changeState(isLoading)
        }

        viewModel.videosUpdated.observe(this) { videos ->
            favouritesList.adapter?.let { (it as GridVideoListAdapter).addAll(videos) }
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                favouritesNoData.unFade()
            } else {
                favouritesNoData.fade()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        favouritesList.adapter?.let {
            (it as GridVideoListAdapter).clear()
        }

        viewModel.resetData()
    }
}
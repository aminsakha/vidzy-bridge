package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.FavouritesViewModel
import kotlinx.android.synthetic.main.activity_favourites.*

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    companion object {
        fun showFavourites(context: Context) {
            context.startActivity(Intent(context, FavouritesActivity::class.java))
        }
    }

    private val viewModel: FavouritesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favourites)

        initViews()
        initObservers()
    }

    private fun initViews() {
        // noData
        favNoData.setData(R.drawable.ic_no_video, R.string.favourites_not_found_error)

        //firebase event
        viewModel.enterFavouriteActivity()

        // search list
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        favouritesList.layoutManager = layoutManager
        favouritesList.itemAnimator = DefaultItemAnimator()
        favouritesList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        favouritesList.adapter = GridVideoListAdapter(itemWidth, arrayListOf(), onClick = { video ->
            viewModel.sendClickOnVideo(video.title)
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

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn){
                goToLoginActivity()
                finish()
            }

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

        viewModel.serialEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showNoInternetEmptyState()
                EmptyStateCause.None -> hideEmptyState()
                EmptyStateCause.Data -> favNoData.unFade()
                else -> showServerEmptyState()
            }
        }


    }


    private fun goToLoginActivity(){
        Toaster.mustLoginMessage(this, getString(R.string.error_not_login))
        startActivity(Intent(this, LoginActivity::class.java))
    }

    override fun onResume() {
        super.onResume()

        favouritesList.adapter?.let {
            (it as GridVideoListAdapter).clear()
        }

        viewModel.resetData()
    }


    private fun showNoInternetEmptyState() {
        favouritesNoData.setData(
            R.drawable.bg_connection_error_fullscreen,
            R.string.error_no_network,
            R.string.retry
            , backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getFavouritesList()
            }
        )
        favouritesNoData.show()
    }

    private fun hideEmptyState() {
        favouritesNoData.hide()
    }

    private fun showServerEmptyState() {
        favouritesNoData.setData(
            R.drawable.bg_server_error_fullscreen,
            R.string.error_server_timeout,
            R.string.retry
            , backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getFavouritesList()
            }
        )
        favouritesNoData.show()
    }
}
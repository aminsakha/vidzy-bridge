package ir.vidzy.app.view.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.view.adapter.CollectionListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.CollectionViewModel
import kotlinx.android.synthetic.main.activity_collection.*
import kotlinx.android.synthetic.main.activity_free_videos.btnBack

@AndroidEntryPoint
class CollectionActivity : AppCompatActivity() {

    private val viewModel: CollectionViewModel by viewModels()

    private var canSendCollectionListEvent = true


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collection)

        initViews()
        initObservers()

    }

    private fun initViews() {

        viewModel.enterCollectionActivity()
        val rowCount = 5
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        collectionList.layoutManager = layoutManager
        collectionList.itemAnimator = DefaultItemAnimator()
        collectionList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        collectionList.adapter =
            CollectionListAdapter(itemWidth, arrayListOf(), onClick = { serial ->
                SeasonActivity.showSerial(this, serialId = serial.id, serial.name)
            })
        collectionList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getAllSerials()
            }
        })

        btnBack.setVidzyClickListener {
            finish()
        }

        collectionList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0 && canSendCollectionListEvent) {
                    //send event to firebase
                    viewModel.sendCollectionScreenEndListEvent()
                    canSendCollectionListEvent = false
                }
            }
        })
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            collectionLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { videos ->
            collectionList.adapter?.let { (it as CollectionListAdapter).addAll(videos) }
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                collectionNoData.unFade()
            } else {
                collectionNoData.fade()
            }
        }
    }
}
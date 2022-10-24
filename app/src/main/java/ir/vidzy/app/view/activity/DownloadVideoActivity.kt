package ir.vidzy.app.view.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.helper.DownloadHelper
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.adapter.DownloadVideoAdapter
import ir.vidzy.app.viewmodel.DownloadVideoViewModel
import kotlinx.android.synthetic.main.activity_download_video.*


@AndroidEntryPoint
class DownloadVideoActivity : AppCompatActivity() {

    private val viewModel: DownloadVideoViewModel by viewModels()
    lateinit var downloadAdapter: DownloadVideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_download_video)

        removeSystemUi(window)
        initViews()
        initObservers()
    }

    fun initViews() {

        downloadsList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        downloadsList.itemAnimator = DefaultItemAnimator()
        downloadsList.setHasFixedSize(true)
        downloadAdapter = DownloadVideoAdapter(arrayListOf(),
            onStartClick = { video, position ->
                if (video.downloadedBytes != video.allBytes) {
                    viewModel.setDownloadingAdapterPosition(position)
                    viewModel.resumeDownloadVideo(this, video)
                } else {
                    SingleVideoActivity.showDownloadedVideo(this, video.toPresentation())
                }
            }, onRemoveClick = { video , position ->
                viewModel.setDownloadingAdapterPosition(position)
                viewModel.removeVideo(video)
            })
        downloadsList.adapter = downloadAdapter

        btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    fun initObservers() {
        viewModel.videos.observe(this) { videos ->
            downloadsList.adapter?.let {
                (it as DownloadVideoAdapter).updateDownloadListItems(videos)
            }
        }

        viewModel.downloadPause.observe(this) {
            viewModel.downloadingAdapterPosition?.let {
                val viewHolder = getRecyclerViewHolder(it)
                viewHolder?.updateText("ادامه دانلود")
            }
        }

        viewModel.downloadingModel.observe(this) {
            it?.let { map ->
                val position = map["position"]
                val downloadedPercent = map["downloadedPercent"]
                updateRecyclerAdapter(position!!, downloadedPercent!!)
            }
        }

/*        viewModel.needRefreshList.observe(this){
            if (it)
                updateRecyclerViewList()
        }*/
    }

/*    private fun updateRecyclerViewList() {
        viewModel.getDownloadVideos()
    }*/

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent)
    }

    private fun getRecyclerViewHolder(position: Int): DownloadVideoAdapter.DownloadViewHolder? {
        val holder = downloadsList.findViewHolderForAdapterPosition(position)
        return if (holder != null) holder as DownloadVideoAdapter.DownloadViewHolder else null
    }

    override fun onBackPressed() {
        DownloadHelper.pauseDownload()
        DownloadHelper.saveDownloadingVideo()
        super.onBackPressed()
    }


}
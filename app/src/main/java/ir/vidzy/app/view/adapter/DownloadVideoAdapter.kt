package ir.vidzy.app.view.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowDownloadVideoBinding
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.widget.DownloadDiffCallBack
import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.model.Video
import kotlin.math.roundToInt


class DownloadVideoAdapter(
    val itemWidth: Int,
    val objects: MutableList<Video>,
    val onStartClick: (Video, Int) -> Unit,
    val onRemoveClick: (Video, Int) -> Unit
) :
    BaseRecyclerAdapter<Video, DownloadVideoAdapter.DownloadViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    fun updateDownloadListItems(employees: List<Video>) {
        val diffCallback = DownloadDiffCallBack(this.objects, employees)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.objects.clear()
        this.objects.addAll(employees)
        diffResult.dispatchUpdatesTo(this)
    }


    fun getRecyclerviewList(): List<Video> {
        return objects.toList()
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return DownloadViewHolder(RowDownloadVideoBinding.inflate(inflater, parent, false))
    }


    override fun onBindViewHolder(holder: DownloadViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class DownloadViewHolder(private val binding: RowDownloadVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: Video, position: Int) {
            binding.video = video

            when (video.downloadState) {
                DownloadState.DOWNLOAD_COMPLETED -> {
                    binding.downloadingProgressBar.hide()
                    binding.percentTextView.hide()
                    binding.imageViewTransparent.hide()
                    binding.startDownload.setImageResource(R.drawable.ic_play_purple)
                }
                DownloadState.IS_DOWNLOADING -> {
                    binding.startDownload.setImageResource(R.drawable.ic_pause)
                }
                DownloadState.IS_PAUSED -> {
                    binding.startDownload.setImageResource(R.drawable.ic_resume_download)
                }
                DownloadState.HAS_ERROR -> {
                    binding.startDownload.setImageResource(R.drawable.ic_retry_download)
                }
            }

/*            binding.videoImage.layoutParams.width = itemWidth
            binding.videoImage.layoutParams.height = (itemWidth / 1.63).roundToInt()*/


            val percent = (video.downloadedBytes?.toDouble()!! / video.size?.toDouble()!!)
            binding.downloadingProgressBar.progress = (percent * 100).roundToInt()

            binding.percentTextView.text = "${(percent * 100).roundToInt()} %"

            binding.startDownload.setVidzyClickListener {
                onStartClick(video, position)
            }

            binding.deleteVideo.setVidzyClickListener {
                onRemoveClick(video, position)
            }

            binding.videoImageView.setVidzyClickListener {
                onStartClick(video, position)
            }
        }

        fun updateProgressBar(downloadedPercent: Int) {
            binding.downloadingProgressBar.setProgress(downloadedPercent, true)
            binding.percentTextView.text = "$downloadedPercent  %"
        }
    }

}
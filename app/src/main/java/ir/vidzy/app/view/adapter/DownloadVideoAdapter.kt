package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowDownloadVideoBinding
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.widget.DownloadDiffCallBack
import ir.vidzy.domain.model.Video
import kotlin.math.roundToInt


class DownloadVideoAdapter(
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

            if (video.isDownloaded!!)
                binding.startDownload.text = "پخش"
            else {
                binding.startDownload.text = "ادامه دانلود"
                binding.startDownload.hide()
            }

            val percent = (video.downloadedBytes?.toDouble()!! / video.allBytes?.toDouble()!!)
            binding.downloadingProgressBar.progress = (percent * 100).roundToInt()

            binding.startDownload.setVidzyClickListener {
                onStartClick(video, position)
            }

            binding.deleteVideo.setVidzyClickListener {
                onRemoveClick(video, position)
            }
        }

        fun updateProgressBar(downloadedPercent: Int) {
            binding.downloadingProgressBar.setProgress(downloadedPercent, true)
            if (downloadedPercent == 100) {
                binding.startDownload.text = "پخش"
                binding.downloadingProgressBar.hide()
            } else {
                binding.startDownload.text = "توقف"
            }
        }

        fun updateText(buttonName: String) {
            binding.startDownload.text = buttonName
        }
    }

}
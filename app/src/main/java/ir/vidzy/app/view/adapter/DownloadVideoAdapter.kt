package ir.vidzy.app.view.adapter

import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowDownloadVideoBinding
import ir.vidzy.app.model.DownloadState
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.widget.DownloadDiffCallBack
import kotlin.math.roundToInt


class DownloadVideoAdapter(
    val objects: MutableList<VideoModel>,
    val onStartClick: (VideoModel, Int) -> Unit,
    val onRemoveClick: (VideoModel, Int) -> Unit
) :
    BaseRecyclerAdapter<VideoModel, DownloadVideoAdapter.DownloadViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    fun updateDownloadListItems(employees: List<VideoModel>) {
        val diffCallback = DownloadDiffCallBack(this.objects, employees)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.objects.clear()
        this.objects.addAll(employees)
        diffResult.dispatchUpdatesTo(this)
    }


    fun getRecyclerviewList(): List<VideoModel> {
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

        fun bind(video: VideoModel, position: Int) {
            binding.video = video

            when (video.downloadState) {
                DownloadState.DOWNLOAD_COMPLETED -> {
                    binding.downloadingProgressBar.hide()
                    binding.imageViewTransparent.hide()
                    binding.startDownload.setImageResource(R.drawable.ic_play_white)
                    binding.playVideoIcon.show()
                }

                DownloadState.IS_DOWNLOADING -> {
                    binding.startDownload.setImageResource(R.drawable.ic_pause)
                    binding.playVideoIcon.gone()
                }

                DownloadState.IS_PAUSED -> {
                    binding.startDownload.setImageResource(R.drawable.ic_resume_download)
                    binding.playVideoIcon.gone()
                }

                DownloadState.HAS_ERROR -> {
                    binding.startDownload.setImageResource(R.drawable.ic_retry_download)
                    binding.playVideoIcon.gone()
                }

                else -> {}
            }


            val percent = (video.downloadedBytes?.toDouble()!! / video.size?.toDouble()!!)
            binding.downloadingProgressBar.progress = (percent * 100).roundToInt()

            val downloaded = video.downloadedBytes!! / (1024 * 1024)
            val total = video.size!! / (1024 * 1024)

            if (percent in 0.0..1.0) {
                binding.percentTextView.text =
                    "${(percent * 100).roundToInt()} %  "
            }

            if (video.downloadState != DownloadState.DOWNLOAD_COMPLETED) {
                binding.sizeTextView.text = "(${downloaded}/${total}) MB"
            } else {
                binding.percentTextView.text =
                    "100 %  "
                binding.sizeTextView.text = "$total MB"
            }

            binding.startDownload.setVidzyClickListener(withScaleAnimation = false) {
                onStartClick(video, position)
            }
            binding.deleteVideo.setVidzyClickListener(withScaleAnimation = false) {
                onRemoveClick(video, position)
            }
            binding.videoImageView.setVidzyClickListener(withScaleAnimation = false) {
                onStartClick(video, position)
            }
            binding.downloadItemHolder.setVidzyClickListener(withScaleAnimation = false) {
                onStartClick(video, position)
            }
            binding.playVideoIcon.setVidzyClickListener(withScaleAnimation = false) {
                onStartClick(video, position)
            }


        }

        fun updateProgressBar(downloadedPercent: Int, videoSize: Long) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                binding.downloadingProgressBar.setProgress(downloadedPercent, true)
            } else
                binding.downloadingProgressBar.progress = downloadedPercent

            binding.percentTextView.text = ""
            val downloaded = ((downloadedPercent / 100f) * videoSize) / (1024 * 1024)
            val total = videoSize / (1024 * 1024)
            binding.percentTextView.text =
                "$downloadedPercent % "

            binding.sizeTextView.text = "( ${downloaded.toInt()}/${total.toInt()} )MB"
        }

    }

}

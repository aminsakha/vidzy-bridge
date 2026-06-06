package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowDownloadVideoBinding
import ir.vidzy.app.model.DownloadStateUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.widget.DownloadDiffCallBack

class DownloadVideoAdapter(
    val objects: MutableList<VideoUiModel>,
    val onStartClick: (VideoUiModel, Int) -> Unit,
    val onRemoveClick: (VideoUiModel, Int) -> Unit,
) : BaseRecyclerAdapter<VideoUiModel, DownloadVideoAdapter.DownloadViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    fun getVideos() = allItems

    fun updateDownloadListItems(employees: List<VideoUiModel>) {
        val diffCallback = DownloadDiffCallBack(this.objects, employees)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.objects.clear()
        this.objects.addAll(employees)
        diffResult.dispatchUpdatesTo(this)
    }

    fun getRecyclerviewList(): List<VideoUiModel> {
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

        fun bind(video: VideoUiModel, position: Int) {
            binding.video = video

            // UI states
            when (video.download?.downloadState) {
                DownloadStateUiModel.DOWNLOAD_COMPLETED -> {
                    binding.downloadingProgressBar.hide()
                    binding.imageViewTransparent.hide()
                    binding.startDownload.setImageResource(R.drawable.ic_play_white)
                    binding.playVideoIcon.show()
                    binding.sizeTextView.text = "${(video.download.size ?: 0) / (1024 * 1024)} MB"
                    binding.percentTextView.text = "100 %"
                }

                DownloadStateUiModel.IS_DOWNLOADING -> {
                    binding.startDownload.setImageResource(R.drawable.ic_pause)
                    binding.playVideoIcon.gone()
                    updateProgress(video)
                }

                DownloadStateUiModel.IS_PAUSED -> {
                    binding.startDownload.setImageResource(R.drawable.ic_resume_download)
                    binding.playVideoIcon.gone()
                }

                DownloadStateUiModel.HAS_ERROR -> {
                    binding.startDownload.setImageResource(R.drawable.ic_retry_download)
                    binding.playVideoIcon.gone()
                    updateProgress(video)
                }

                else -> {}
            }

            // Click listeners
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

        private fun updateProgress(video: VideoUiModel) {
            val totalSize = video.download?.size ?: return
            if (totalSize == 0L) return

            val progress = (((video.download.downloadedBytes ?: 0) * 100) / totalSize).toInt()
            binding.downloadingProgressBar.progress = progress
        }

        fun updateProgressBar(downloadedPercent: Int) {
            binding.percentTextView.text = "$downloadedPercent %"
            binding.downloadingProgressBar.progress = downloadedPercent
            val videoModel = getVideos()[bindingAdapterPosition]

            val totalSize = (videoModel.download?.size ?: 0) / (1024 * 1024)
            val downloadedSize = (downloadedPercent * totalSize) / 100

            if (videoModel.download?.downloadState != DownloadStateUiModel.DOWNLOAD_COMPLETED)
                binding.sizeTextView.text = "(${downloadedSize}/${totalSize}) MB"
        }
    }
}

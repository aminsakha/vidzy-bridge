package ir.kidzyland.story.view.adapter

import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.domain.models.story.DownloadState
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridDownloadCardBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadTopRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class GridDownloadedStoriesAdapter(
    val objects: MutableList<StoryUiModel>,
    val itemWidth: Int,
    val onClick: (StoryUiModel) -> Unit,
    val onDeleteClicked: (StoryUiModel) -> Unit,
    val onPauseDownloadClicked: (StoryUiModel) -> Unit,
    val onResumeDownloadClicked: (StoryUiModel) -> Unit,
) :
    BaseRecyclerAdapter<StoryUiModel, GridDownloadedStoriesAdapter.DownloadListViewHolder>(
        objects
    ) {

    fun updateDownloadListItems(employees: List<StoryUiModel>) {
        val diffCallback = DownloadDiffCallBack(this.objects, employees)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.objects.clear()
        this.objects.addAll(employees)
        diffResult.dispatchUpdatesTo(this)
    }

    fun getStories() = allItems

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): GridDownloadedStoriesAdapter.DownloadListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return DownloadListViewHolder(RowGridDownloadCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(
        holder: GridDownloadedStoriesAdapter.DownloadListViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    inner class DownloadListViewHolder(private val binding: RowGridDownloadCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryUiModel) =
            with(binding) {
                this.story = story
                executePendingBindings()

                bgItem.layoutParams.apply {
                    width = itemWidth
                    height = (itemWidth * 1.32f).toInt()
                }

                storyPicture.loadTopRoundedImage(
                    imageUrl =
                        createImageUrlFromHash(
                            imageHash = story.coverImage,
                            size = ImageSize.LARGE,
                        ),
                    cornerInPixel =
                        root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal),
                )

                if (story.downloadState == DownloadState.IS_DOWNLOADING) {
                    btnDeleteStory.hide()
                } else {
                    btnDeleteStory.show()
                    btnDeleteStory.setStoryClickListener { onDeleteClicked(story) }
                }

                when (story.downloadState) {
                    DownloadState.DOWNLOAD_COMPLETED -> {
                        parentCard.setStoryClickListener { onClick(story) }
                        btnOpenStory.show()
                        downloadProgress.gone()
                        btnPauseDownload.gone()
                    }

                    DownloadState.IS_PAUSED,
                    DownloadState.HAS_ERROR -> {
                        btnOpenStory.gone()
                        downloadProgress.show()
                        btnPauseDownload.show()
                        btnPauseDownload.setImageResource(R.drawable.ic_download_refresh)
                        btnPauseDownload.setStoryClickListener { onResumeDownloadClicked(story) }

                        updateProgress(story)
                    }

                    else -> {
                        btnOpenStory.gone()
                        downloadProgress.show()
                        btnPauseDownload.show()
                        btnPauseDownload.setImageResource(R.drawable.ic_download_pause)
                        btnPauseDownload.setStoryClickListener { onPauseDownloadClicked(story) }

                        updateProgress(story)
                    }
                }
            }

        private fun updateProgress(story: StoryUiModel) {
            val totalSize = story.size ?: return
            if (totalSize == 0L) return

            val progress = ((story.downloadedBytes * 100) / totalSize).toInt()
            binding.downloadProgress.progress = progress
        }

        fun updateProgressBar(downloadedPercent: Int) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                binding.downloadProgress.setProgress(downloadedPercent, true)
            } else binding.downloadProgress.progress = downloadedPercent
        }
    }

    inner class DownloadDiffCallBack(
        private val oldEmployeeList: List<StoryUiModel>,
        private val newEmployeeList: List<StoryUiModel>,
    ) : DiffUtil.Callback() {

        override fun getOldListSize(): Int {
            return oldEmployeeList.size
        }

        override fun getNewListSize(): Int {
            return newEmployeeList.size
        }

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldEmployeeList[oldItemPosition].entityId ==
                newEmployeeList[newItemPosition].entityId
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldEmployeeList[oldItemPosition] == newEmployeeList[newItemPosition]
        }

        override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
            return super.getChangePayload(oldItemPosition, newItemPosition)
        }
    }
}

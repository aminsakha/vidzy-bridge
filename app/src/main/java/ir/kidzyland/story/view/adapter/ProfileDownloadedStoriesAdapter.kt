package ir.kidzyland.story.view.adapter

import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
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

class ProfileDownloadedStoriesAdapter(
    objects: MutableList<StoryUiModel>,
    val onClick: (StoryUiModel) -> Unit,
    val onDeleteClicked: (StoryUiModel) -> Unit,
    val onPauseDownloadClicked: (StoryUiModel) -> Unit,
    val onResumeDownloadClicked: (StoryUiModel) -> Unit,
    val totalSlots: Int,
) :
    BaseRecyclerAdapter<StoryUiModel, ProfileDownloadedStoriesAdapter.DownloadListViewHolder>(
        objects
    ) {

    private val REAL_ITEM_VIEW_TYPE = 1
    private val EMPTY_ITEM_VIEW_TYPE = 0

    override fun getItemCount(): Int = totalSlots

    fun getStories() = allItems

    override fun getItemViewType(position: Int): Int {
        return if (position < allItems.size) REAL_ITEM_VIEW_TYPE else EMPTY_ITEM_VIEW_TYPE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadListViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DownloadListViewHolder(RowGridDownloadCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: DownloadListViewHolder, position: Int) {
        if (getItemViewType(position) == REAL_ITEM_VIEW_TYPE) {
            holder.bindStory(getItem(position))
        } else {
            holder.bindPlaceHolder()
        }
    }

    fun replaceItems(newStories: List<StoryUiModel>) {
        clear()
        addAll(newStories)
    }

    inner class DownloadListViewHolder(private val binding: RowGridDownloadCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindStory(story: StoryUiModel) =
            with(binding) {
                this.story = story
                executePendingBindings()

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

        fun bindPlaceHolder() {
            binding.parentCard.gone()
            binding.btnDeleteStory.gone()
            binding.emptyItemImage.show()
        }
    }
}

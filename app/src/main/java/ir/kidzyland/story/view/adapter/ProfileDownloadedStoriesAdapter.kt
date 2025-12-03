package ir.kidzyland.story.view.adapter

import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridDownloadCardBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class ProfileDownloadedStoriesAdapter(
    val itemWidth: Int,
    val objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    val onDeleteClicked: (StoryModel) -> Unit,
    val onPauseDownloadClicked: (StoryModel) -> Unit,
    val onResumeDownloadClicked: (StoryModel) -> Unit,
    val totalSlots: Int
) : BaseRecyclerAdapter<StoryModel, ProfileDownloadedStoriesAdapter.DownloadListViewHolder>(objects) {

    private val REAL_ITEM_VIEW_TYPE = 1
    private val EMPTY_ITEM_VIEW_TYPE = 0

    fun updateDownloadListItems(newItems: List<StoryModel>) {
        objects.clear()
        objects.addAll(newItems)
        // Using notifyDataSetChanged() here is fine since we only show a fixed small list (6 items).
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int = totalSlots

    fun getStories() = allItems

    override fun getItemViewType(position: Int): Int {
        return if (position < allItems.size) REAL_ITEM_VIEW_TYPE else EMPTY_ITEM_VIEW_TYPE
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DownloadListViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DownloadListViewHolder(RowGridDownloadCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(
        holder: DownloadListViewHolder,
        position: Int
    ) {
        if (getItemViewType(position) == REAL_ITEM_VIEW_TYPE) {
            holder.bindStory(objects[position])
        } else {
            holder.bindPlaceHolder()
        }
    }

    inner class DownloadListViewHolder(private val binding: RowGridDownloadCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindStory(story: StoryModel) = with(binding) {
            this.story = story
            executePendingBindings()

            bgItem.layoutParams.apply {
                width = itemWidth
                height = (itemWidth * 1.32f).toInt()
            }

            storyPicture.loadImageWithRoundedCornersLargeForSearch(
                story.coverImage,
                root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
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

                DownloadState.IS_PAUSED , DownloadState.HAS_ERROR -> {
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

        private fun updateProgress(story: StoryModel) {
            val totalSize = story.size ?: return
            if (totalSize == 0L) return

            val progress = ((story.downloadedBytes * 100) / totalSize).toInt()
            binding.downloadProgress.progress = progress
        }


        fun updateProgressBar(downloadedPercent: Int) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                binding.downloadProgress.setProgress(downloadedPercent, true)
            } else
                binding.downloadProgress.progress = downloadedPercent
        }


        fun bindPlaceHolder() {
            binding.parentCard.gone()
            binding.btnDeleteStory.gone()
            binding.emptyItemImage.layoutParams.width = itemWidth
            binding.emptyItemImage.layoutParams.height = (itemWidth * 1.32f).toInt()
            binding.emptyItemImage.show()
        }
    }
}
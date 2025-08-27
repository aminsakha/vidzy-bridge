package ir.kidzyland.story.view.adapter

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
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    val onDeleteClicked: (StoryModel) -> Unit,
    val onPauseDownloadClicked: (StoryModel) -> Unit,
    val onResumeDownloadClicked: (StoryModel) -> Unit,
    val totalSlots: Int
) : BaseRecyclerAdapter<StoryModel, ProfileDownloadedStoriesAdapter.DownloadListViewHolder>(objects) {

    private val REAL_ITEM_VIEW_TYPE = 1
    private val EMPTY_ITEM_VIEW_TYPE = 0

    override fun getItemCount(): Int = totalSlots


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
            if (position < allItems.size)
                holder.bindStory(getItem(position))
        } else {
            holder.bindPlaceHolder()
        }
    }

    inner class DownloadListViewHolder(private val binding: RowGridDownloadCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindStory(story: StoryModel) {
            binding.story = story
            binding.executePendingBindings()
            binding.bgItem.layoutParams.width = itemWidth
            binding.bgItem.layoutParams.height = (itemWidth * 1.32f).toInt()

            binding.storyPicture.loadImageWithRoundedCornersLargeForSearch(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
            )

            //delete
            if (story.downloadState == DownloadState.IS_DOWNLOADING) {
                binding.btnDeleteStory.hide()
            } else {
                binding.btnDeleteStory.show()
                binding.btnDeleteStory.setStoryClickListener {
                    onDeleteClicked(story)
                }
            }

            //complete
            if (story.downloadState == DownloadState.DOWNLOAD_COMPLETED) {
                binding.parentCard.setStoryClickListener {
                    onClick(story)
                }

                binding.btnOpenStory.show()
                binding.downloadProgress.gone()
                binding.btnPauseDownload.gone()

            } else {
                binding.btnOpenStory.gone()
                binding.downloadProgress.show()
                binding.btnPauseDownload.show()

                if (story.downloadState == DownloadState.IS_PAUSED) {
                    binding.btnPauseDownload.setImageResource(R.drawable.ic_download_refresh)
                    binding.btnPauseDownload.setStoryClickListener {
                        onResumeDownloadClicked(story)
                    }
                } else {
                    binding.btnPauseDownload.setImageResource(R.drawable.ic_download_pause)
                    binding.btnPauseDownload.setStoryClickListener {
                        onPauseDownloadClicked(story)
                    }
                }

                story.downloadedBytes.let {
                    story.size?.let {
                        if (story.size!!.toInt() != 0)
                            binding.downloadProgress.progress =
                                ((story.downloadedBytes * 100) / story.size!!).toInt()
                    }
                }
            }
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
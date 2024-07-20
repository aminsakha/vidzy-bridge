package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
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

class GridDownloadedStoriesAdapter(
    val itemWidth: Int,
    val onClick: (StoryModel) -> Unit,
    val onDeleteClicked: (StoryModel) -> Unit,
    val onPauseDownloadClicked: (StoryModel) -> Unit,
    val onResumeDownloadClicked: (StoryModel) -> Unit
) : ListAdapter<StoryModel, GridDownloadedStoriesAdapter.DownloadListViewHolder>(DiffCallback()) {

    private class DiffCallback : DiffUtil.ItemCallback<StoryModel>() {
        override fun areItemsTheSame(oldItem: StoryModel, newItem: StoryModel) =
            oldItem.entityId == newItem.entityId

        override fun areContentsTheSame(
            oldItem: StoryModel,
            newItem: StoryModel
        ): Boolean {
            return oldItem.entityId == newItem.entityId && oldItem.downloadedBytes == newItem.downloadedBytes && oldItem.downloadState == newItem.downloadState
        }
    }

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GridDownloadedStoriesAdapter.DownloadListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return DownloadListViewHolder(RowGridDownloadCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(
        holder: GridDownloadedStoriesAdapter.DownloadListViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class DownloadListViewHolder(private val binding: RowGridDownloadCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryModel) {
            binding.story = story
            binding.executePendingBindings()
            binding.bgItem.layoutParams.width = itemWidth
            binding.bgItem.layoutParams.height = (itemWidth * 1.32f).toInt()

            binding.storyPicture.loadImageWithRoundedCornersLargeForSearch(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
            )


            if (story.downloadState == DownloadState.IS_DOWNLOADING) {
                binding.btnDeleteStory.hide()
            } else {
                binding.btnDeleteStory.show()
            }

            binding.btnDeleteStory.setStoryClickListener {
                onDeleteClicked(story)
            }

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

                if (story.downloadState == DownloadState.IS_PAUSED) {
                    binding.btnPauseDownload.setImageResource(R.drawable.ic_download_refresh)
                    binding.btnPauseDownload.setStoryClickListener {
                        onResumeDownloadClicked(story)
//                        binding.btnPauseDownload.gone()
//                        binding.btnDeleteStory.hide()
                    }
                }else{
                    binding.btnPauseDownload.setImageResource(R.drawable.ic_download_pause)
                    binding.btnPauseDownload.setStoryClickListener {
                        onPauseDownloadClicked(story)
                    }
                }

                binding.btnPauseDownload.show()

                story.downloadedBytes?.let {
                    story.size?.let {
                        if (story.size!!.toInt() != 0)
                            binding.downloadProgress.progress =
                                ((story.downloadedBytes!! * 100) / story.size!!).toInt()
                    }
                }
            }
        }
    }
}
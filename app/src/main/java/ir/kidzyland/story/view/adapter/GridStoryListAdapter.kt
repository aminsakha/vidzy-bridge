package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter.BaseDiffCallback
import ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter.BasePagingAdapter
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridStoryBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadTopRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridStoryListAdapter(
    recyclerView: RecyclerView,
    val itemWidth: Int,
    val onClick: (StoryUiModel) -> Unit,
) :
    BasePagingAdapter<StoryUiModel, GridStoryListAdapter.ListStoryViewHolder>(
        BaseDiffCallback(
            { oldItem, newItem -> oldItem.entityId == newItem.entityId },
            { oldItem, newItem -> oldItem == newItem },
        ),
        recyclerView,
        R.layout.row_grid_story,
    ) {

    inner class ListStoryViewHolder(private val binding: RowGridStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryUiModel) {
            binding.story = story
            binding.executePendingBindings()

            binding.btnOpenStory.setImageResource(
                if (story.isStoryDownloaded()) R.mipmap.ic_download_purple
                else R.mipmap.ic_play_purple
            )

            binding.bgItem.layoutParams.width = itemWidth
            binding.bgItem.layoutParams.height = (itemWidth * 1.3f).toInt()

            binding.storyImage.loadTopRoundedImage(
                imageUrl =
                    createImageUrlFromHash(imageHash = story.previewImage, size = ImageSize.LARGE),
                cornerInPixel =
                    binding.root.context.resources.getDimensionPixelSize(
                        R.dimen.corner_radius_xNormal
                    ),
            )

            binding.parent.setStoryClickListener { onClick(story) }
            if (story.episode != null) {
                binding.episode.visibility = VISIBLE
                binding.episode.text = story.episode
            } else binding.episode.visibility = GONE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListStoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ListStoryViewHolder(RowGridStoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ListStoryViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }
}

package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter.BaseDiffCallback
import ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter.BasePagingAdapter
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowSearchStoryBinding
import ir.kidzyland.story.model.story.SearchedStoryStateModel
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadTopRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class SearchStoryAdapter(recyclerView: RecyclerView, val onClick: (StoryUiModel) -> Unit) :
    BasePagingAdapter<SearchedStoryStateModel, SearchStoryAdapter.SearchStoryViewHolder>(
        BaseDiffCallback(
            { oldItem, newItem -> oldItem.second.entityId == newItem.second.entityId },
            { oldItem, newItem -> oldItem == newItem },
        ),
        recyclerView,
        R.layout.row_search_story,
    ) {

    inner class SearchStoryViewHolder(private val binding: RowSearchStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val storyStateModel = getItem(position)
            val story = storyStateModel?.second ?: return
            binding.story = story
            binding.executePendingBindings()
            binding.storyImage.loadTopRoundedImage(
                imageUrl =
                    createImageUrlFromHash(imageHash = story.previewImage, size = ImageSize.LARGE),
                cornerInPixel =
                    binding.root.context.resources.getDimensionPixelSize(
                        R.dimen.corner_radius_xNormal
                    ),
            )
            binding.root.setStoryClickListener { onClick(story) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchStoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return SearchStoryViewHolder(RowSearchStoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SearchStoryViewHolder, position: Int) {
        holder.bind(position)
    }
}

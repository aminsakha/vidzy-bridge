package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowFavItemBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.view.adapter.basaAdapter.BaseDiffCallback
import ir.kidzyland.story.view.adapter.basaAdapter.BasePagingAdapter
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadTopRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridFavListAdapter(
    recyclerView: RecyclerView,
    val onClick: (StoryUiModel) -> Unit,
    val onUnFavClick: (StoryUiModel) -> Unit,
) :
    BasePagingAdapter<StoryUiModel, GridFavListAdapter.FavListViewHolder>(
        BaseDiffCallback(
            { oldItem, newItem -> oldItem.entityId == newItem.entityId },
            { oldItem, newItem -> oldItem == newItem },
        ),
        recyclerView,
        R.layout.row_grid_story,
    ) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return FavListViewHolder(RowFavItemBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: FavListViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class FavListViewHolder(private val binding: RowFavItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryUiModel) {
            binding.story = story
            binding.executePendingBindings()

            binding.storyPicture.loadTopRoundedImage(
                imageUrl = createImageUrlFromHash(imageHash = story.previewImage),
                cornerInPixel =
                    binding.root.context.resources.getDimensionPixelSize(
                        R.dimen.corner_radius_xNormal
                    ),
            )

            binding.txtTitle.isSelected = true

            binding.unFavButton.setStoryClickListener { onUnFavClick(story) }

            binding.parent.setStoryClickListener { onClick(story) }
        }
    }
}

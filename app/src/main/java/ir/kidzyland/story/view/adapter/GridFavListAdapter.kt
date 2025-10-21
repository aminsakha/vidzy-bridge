package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter.BaseDiffCallback
import ir.androidcoder.pagingrecyclerviewlibrary.basaAdapter.BasePagingAdapter
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridFavCardBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridFavListAdapter(
    recyclerView: RecyclerView,
    val itemWidth: Int,
    val onClick: (StoryModel) -> Unit,
) : BasePagingAdapter<StoryModel, GridFavListAdapter.FavListViewHolder>(
    BaseDiffCallback(
        { oldItem, newItem -> oldItem.entityId == newItem.entityId },
        { oldItem, newItem -> oldItem == newItem }
    ),
    recyclerView,
    R.layout.row_grid_story
) {

    private lateinit var inflater: LayoutInflater
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return FavListViewHolder(RowGridFavCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: FavListViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class FavListViewHolder(private val binding: RowGridFavCardBinding) :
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

            binding.parent.setStoryClickListener { onClick(story) }
        }
    }
}
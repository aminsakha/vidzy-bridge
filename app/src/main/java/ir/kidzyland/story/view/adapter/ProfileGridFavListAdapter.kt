package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowFavItemBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.view.adapter.basaAdapter.BaseRecyclerAdapter
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.loadTopRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class ProfileGridFavListAdapter(
    objects: MutableList<StoryUiModel>,
    val onClick: (StoryUiModel) -> Unit,
    val onUnFavClick: (StoryUiModel) -> Unit,
    val totalSlots: Int,
) : BaseRecyclerAdapter<StoryUiModel, ProfileGridFavListAdapter.FavListViewHolder>(objects) {

    private val REAL_ITEM_VIEW_TYPE = 1
    private val EMPTY_ITEM_VIEW_TYPE = 0

    override fun getItemCount(): Int = totalSlots

    override fun getItemViewType(position: Int): Int {
        return if (position < allItems.size) REAL_ITEM_VIEW_TYPE else EMPTY_ITEM_VIEW_TYPE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavListViewHolder {
        val binding = RowFavItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavListViewHolder, position: Int) {
        if (getItemViewType(position) == REAL_ITEM_VIEW_TYPE) {
            if (position < allItems.size) holder.bindStory(getItem(position))
        } else {
            holder.bindPlaceHolder()
        }
    }

    inner class FavListViewHolder(private val binding: RowFavItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindStory(story: StoryUiModel) {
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

        fun bindPlaceHolder() {
            binding.bgItem.gone()
            binding.unFavButton.gone()
            binding.emptyItemImage.show()
        }
    }
}

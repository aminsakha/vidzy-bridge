package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridFavCardBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class ProfileGridFavListAdapter(
    val itemWidth: Int,
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    val onUnFavClick: (StoryModel) -> Unit,
    private var isSubsActivated: Boolean = false,
    val totalSlots: Int
) :
    BaseRecyclerAdapter<StoryModel, ProfileGridFavListAdapter.FavListViewHolder>(objects) {

    private val REAL_ITEM_VIEW_TYPE = 1
    private val EMPTY_ITEM_VIEW_TYPE = 0

    override fun getItemCount(): Int = totalSlots


    override fun getItemViewType(position: Int): Int {
        return if (position < allItems.size) REAL_ITEM_VIEW_TYPE else EMPTY_ITEM_VIEW_TYPE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavListViewHolder {
        val binding = RowGridFavCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FavListViewHolder(binding)
    }


    override fun onBindViewHolder(holder: FavListViewHolder, position: Int) {
        if (getItemViewType(position) == REAL_ITEM_VIEW_TYPE) {
            if (position < allItems.size)
                holder.bindStory(getItem(position))
        } else {
            holder.bindPlaceHolder()
        }
    }

    inner class FavListViewHolder(private val binding: RowGridFavCardBinding) :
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

            binding.unFavButton.setStoryClickListener { onUnFavClick(story) }

            binding.parent.setStoryClickListener { onClick(story) }
        }

        fun bindPlaceHolder() {
            binding.bgItem.gone()
            binding.unFavButton.gone()
            binding.emptyItemImage.layoutParams.width = itemWidth
            binding.emptyItemImage.layoutParams.height = (itemWidth * 1.32f).toInt()
            binding.emptyItemImage.show()
        }
    }

    fun updateSubscriptionStatus() {
        isSubsActivated = true
        notifyItemRangeChanged(0, itemCount)
    }
}
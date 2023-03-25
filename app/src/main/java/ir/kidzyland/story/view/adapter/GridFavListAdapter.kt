package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridFavCardBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridFavListAdapter(
    val itemWidth: Int,
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    private var isSubsActivated: Boolean = false
) :
    BaseRecyclerAdapter<StoryModel, GridFavListAdapter.FavListViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return FavListViewHolder(RowGridFavCardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: FavListViewHolder, position: Int) {
        holder.bind(getItem(position))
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

    fun updateSubscriptionStatus() {
        isSubsActivated = true
        notifyItemRangeChanged(0, itemCount)
    }
}
package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridFavBinding
import ir.kidzyland.story.databinding.RowGridStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForList
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

// FIXME : Use ListAdapter and diffUtil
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

        return FavListViewHolder(RowGridFavBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: FavListViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class FavListViewHolder(private val binding: RowGridFavBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryModel) {
            binding.story = story
            binding.executePendingBindings()


            binding.parent.layoutParams.width = itemWidth
            binding.parent.layoutParams.height = (itemWidth * 1.32f).toInt()
            binding.itemBg.layoutParams.width = itemWidth
            binding.itemBg.layoutParams.height = (itemWidth * 1.32f).toInt()
            binding.storyPictureParent.layoutParams.width = itemWidth
            binding.storyPictureParent.layoutParams.height = itemWidth

            binding.storyPicture.loadImageWithRoundedCornersLargeForList(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.home_story_row_image_corner_radius),
                R.color.transparent
            )

            binding.parent.setStoryClickListener { onClick(story) }


        }
    }

    fun updateSubscriptionStatus() {
        isSubsActivated = true
        notifyItemRangeChanged(0, itemCount)
    }
}
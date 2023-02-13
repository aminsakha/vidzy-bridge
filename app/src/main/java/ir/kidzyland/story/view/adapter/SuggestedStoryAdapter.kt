package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridStoryBinding
import ir.kidzyland.story.databinding.RowSuggestedStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForList
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class SuggestedStoryAdapter(
    val itemWidth: Int,
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    private var isSubsActivated: Boolean = false
) :
    BaseRecyclerAdapter<StoryModel, SuggestedStoryAdapter.ListStoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListStoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return ListStoryViewHolder(RowSuggestedStoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ListStoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class ListStoryViewHolder(private val binding: RowSuggestedStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryModel) {
            binding.story = story
            binding.executePendingBindings()

            binding.storyImage.layoutParams.width = itemWidth
            binding.storyImage.layoutParams.height = itemWidth

            binding.storyImage.loadImageWithRoundedCornersLargeForList(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal),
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
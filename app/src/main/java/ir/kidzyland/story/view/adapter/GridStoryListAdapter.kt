package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridStoryListAdapter(
    val itemWidth: Int,
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
    private var isSubsActivated: Boolean = false
) :
    BaseRecyclerAdapter<StoryModel, GridStoryListAdapter.ListStoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListStoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return ListStoryViewHolder(RowGridStoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ListStoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class ListStoryViewHolder(private val binding: RowGridStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryModel) {
            binding.story = story
            binding.executePendingBindings()

            binding.btnOpenStory.setIcon(
                if (story.isStoryDownloaded()) R.drawable.ic_download else R.drawable.ic_play_story
            )

            binding.bgItem.layoutParams.width = itemWidth
            binding.bgItem.layoutParams.height = (itemWidth * 1.3f).toInt()

            binding.storyImage.loadImageWithRoundedCornersLargeForSearch(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
            )

            binding.parent.setStoryClickListener { onClick(story) }
            if (story.episode != null) {
                binding.episode.visibility = VISIBLE
                binding.episode.text = story.episode
            } else
                binding.episode.visibility = GONE
        }
    }

    fun updateSubscriptionStatus() {
        isSubsActivated = true
        notifyItemRangeChanged(0, itemCount)
    }
}
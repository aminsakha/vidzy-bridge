package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowGridCampaignStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridCampaignStoryListAdapter(
    val itemWidth: Int,
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit,
) :
    BaseRecyclerAdapter<StoryModel, GridCampaignStoryListAdapter.ListStoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListStoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return ListStoryViewHolder(RowGridCampaignStoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ListStoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class ListStoryViewHolder(private val binding: RowGridCampaignStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryModel) {
            binding.apply {
                this.story = story
                executePendingBindings()

                btnOpenStory.setIcon(
                    if (story.isStoryDownloaded()) R.drawable.ic_download else R.drawable.ic_play_story
                )

                bgItem.layoutParams.width = itemWidth
                bgItem.layoutParams.height = (itemWidth * 1.3f).toInt()

                storyImage.loadImageWithRoundedCornersLargeForSearch(
                    story.previewImage,
                    root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
                )

                parentCard.setStoryClickListener { onClick(story) }

                if (story.episode != null) {
                    episode.visibility = VISIBLE
                    episode.text = story.episode
                } else
                    episode.visibility = GONE

                icDone.visibility = if (story.isDoneInCampaign) VISIBLE else INVISIBLE

            }
        }
    }
}
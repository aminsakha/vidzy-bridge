package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowSearchStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForSearch
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class SearchStoryAdapter(
    objects: MutableList<StoryModel>,
    val onClick: (StoryModel) -> Unit
) :
    BaseRecyclerAdapter<StoryModel, SearchStoryAdapter.SearchStoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchStoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return SearchStoryViewHolder(RowSearchStoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SearchStoryViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class SearchStoryViewHolder(private val binding: RowSearchStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val story = getItem(position)
            binding.story = story
            binding.executePendingBindings()
            binding.btnOpenStory.setIcon(
                if (story.isStoryDownloaded()) R.drawable.ic_download else R.drawable.ic_play_story
            )
            binding.storyImage.loadImageWithRoundedCornersLargeForSearch(
                story.previewImage,
                binding.root.context.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
            )
            binding.root.setStoryClickListener {
                onClick(story)
            }
        }
    }


}
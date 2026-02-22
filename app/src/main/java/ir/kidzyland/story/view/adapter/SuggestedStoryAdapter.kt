package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowSuggestedStoryBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class SuggestedStoryAdapter(
    objects: MutableList<StoryUiModel>,
    val onClick: (StoryUiModel) -> Unit,
) : BaseRecyclerAdapter<StoryUiModel, SuggestedStoryAdapter.ListStoryViewHolder>(objects) {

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

        fun bind(story: StoryUiModel) {
            binding.story = story
            binding.executePendingBindings()

            binding.storyImage.loadRoundedImage(
                imageUrl =
                    createImageUrlFromHash(imageHash = story.previewImage, size = ImageSize.LARGE),
                cornerInPixel =
                    binding.root.context.resources.getDimensionPixelSize(
                        R.dimen.corner_radius_xNormal
                    ),
                placeholder = R.color.transparent,
            )

            binding.parent.setStoryClickListener { onClick(story) }
        }
    }
}

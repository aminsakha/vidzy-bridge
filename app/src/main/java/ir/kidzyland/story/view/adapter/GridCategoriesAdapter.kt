package ir.kidzyland.story.view.adapter

import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowCategoryBinding
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadRoundedImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridCategoriesAdapter(
    objects: MutableList<CategoryUiModel>,
    val onClick: (CategoryUiModel) -> Unit,
) : BaseRecyclerAdapter<CategoryUiModel, GridCategoriesAdapter.CategoryViewHolder>(objects) {

    companion object {
        const val PAYLOAD_NIGHT_MODE = "payload_night_mode"
    }

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CategoryViewHolder(RowCategoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(
        holder: CategoryViewHolder,
        position: Int,
        payloads: MutableList<Any>,
    ) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
            return
        }

        if (payloads.contains(PAYLOAD_NIGHT_MODE)) {
            val item = getItem(position)
            holder.binding.storyCategoryName.setTextColor(
                ContextCompat.getColor(
                    holder.binding.storyCategoryName.context,
                    if (item.nightMode) R.color.white else R.color.secondaryText,
                )
            )
        }
    }

    inner class CategoryViewHolder(val binding: RowCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(categoryUiModel: CategoryUiModel) {
            binding.apply {
                storyCategoryImage.loadRoundedImage(
                    imageUrl =
                        createImageUrlFromHash(
                            imageHash = categoryUiModel.iconSquare,
                            size = ImageSize.LARGE,
                        ),
                    cornerInPixel =
                        binding.root.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal),
                    placeholder = R.drawable.ic_all_stories_round_corner,
                )
                storyCategoryName.text = categoryUiModel.name
                storyCategoryName.isSelected = true
                root.setStoryClickListener { onClick(categoryUiModel) }

                storyCategoryName.setTextColor(
                    ContextCompat.getColor(
                        storyCategoryName.context,
                        if (categoryUiModel.nightMode) R.color.white else R.color.secondaryText,
                    )
                )
            }
            binding.root.fadeIn(1000)
        }
    }
}

// Extension function for fade-in animation
fun View.fadeIn(duration: Long = 500) {
    this.apply {
        visibility = View.VISIBLE // Ensure the view is visible
        alpha = 0.5f // Start from fully transparent
        ObjectAnimator.ofFloat(this, "alpha", 1f).apply {
            this.duration = duration
            start()
        }
    }
}

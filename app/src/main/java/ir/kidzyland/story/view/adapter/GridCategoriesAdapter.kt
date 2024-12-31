package ir.kidzyland.story.view.adapter

import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowCategoryBinding
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.view.utils.extension.dpToPx
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForList
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridCategoriesAdapter(
    val itemWidth: Int,
    objects: MutableList<TagTreeModel>,
    val onClick: (TagTreeModel) -> Unit,
) :
    BaseRecyclerAdapter<TagTreeModel, GridCategoriesAdapter.CategoryViewHolder>(objects) {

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

    inner class CategoryViewHolder(private val binding: RowCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(tagTreeModel: TagTreeModel) {
            binding.apply {
                storyCategoryImage.loadImageWithRoundedCornersLargeForList(
                    tagTreeModel.iconSquare,
                    binding.root.resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal),
                    placeholder = R.drawable.ic_all_stories_round_corner
                )
                storyCategoryName.text = tagTreeModel.name
                storyCategoryName.isSelected = true
                root.setStoryClickListener {
                    onClick(tagTreeModel)
                }

                tagTreeModel.code?.let { code ->
                    val layoutParams = imageBorder.layoutParams as ViewGroup.MarginLayoutParams

                    if (code == BuildConfig.LIST_TAG_NEW_CAT_ID) {
                        newBadge.visibility = View.VISIBLE
                        storyNewCategoryBorder.visibility = View.VISIBLE

                        var padding = 10
                        binding.root.context?.let {
                            padding = binding.root.context.dpToPx(4)
                        }
                        layoutParams.setMargins(
                            padding,
                            padding,
                            padding,
                            padding
                        )

                    } else {
                        newBadge.visibility = View.INVISIBLE
                        storyNewCategoryBorder.visibility = View.INVISIBLE
                        layoutParams.setMargins(0, 0, 0, 0)
                    }
                }

                storyCategoryName.setTextColor(
                    ContextCompat.getColor(
                        storyCategoryName.context,
                        if (tagTreeModel.nightMode)
                            R.color.white
                        else
                            R.color.secondaryText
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
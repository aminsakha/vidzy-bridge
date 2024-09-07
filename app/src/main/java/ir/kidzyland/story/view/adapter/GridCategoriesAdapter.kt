package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowCategoryBinding
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLargeForList
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class GridCategoriesAdapter(
    val itemWidth: Int,
    objects: MutableList<TagTreeModel>,
    val onClick: (TagTreeModel) -> Unit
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
                root.setOnClickListener {
                    binding.root.setStoryClickListener {
                        onClick(tagTreeModel)
                    }
                }

                tagTreeModel.code?.let { code ->
                    newBadge.visibility = if (code == BuildConfig.LIST_TAG_NEW_CAT_ID )  View.VISIBLE else View.INVISIBLE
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
        }
    }
}
package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.databinding.RowStoryCategoryBinding
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.loadCircleImage
import ir.kidzyland.story.view.utils.extension.show

class CategoryAdapter(
    objects: MutableList<TagTreeModel>,
    val onClick: (TagTreeModel) -> Unit
) :
    BaseRecyclerAdapter<TagTreeModel, CategoryAdapter.CategoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CategoryViewHolder(RowStoryCategoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class CategoryViewHolder(private val binding: RowStoryCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            val category = getItem(position)
            binding.apply {
                storyCategoryImage.loadCircleImage(category.image)
                storyCategoryName.text = category.name
                storyCategoryName.isSelected = true
                if (category.selected) {
                    bgSelectedCategory.show()
                } else
                    bgSelectedCategory.gone()
                root.setOnClickListener {
                    onClick(category)
                    selectDependentUser(position)
                }
            }
        }
    }

    fun selectDependentUser(position: Int) {
        try {
            allItems.forEach {
                it.selected = false
            }
            allItems[position].selected = true
            notifyDataSetChanged()
        } catch (e: Exception) {
        }
    }

}
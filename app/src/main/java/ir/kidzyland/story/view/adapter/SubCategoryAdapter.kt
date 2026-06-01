package ir.kidzyland.story.view.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowSubTagBinding
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.view.adapter.basaAdapter.BaseRecyclerAdapter

class SubCategoryAdapter(
    objects: MutableList<CategoryUiModel>,
    val onClick: (CategoryUiModel) -> Unit
) :
    BaseRecyclerAdapter<CategoryUiModel, SubCategoryAdapter.SubCategoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubCategoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return SubCategoryViewHolder(RowSubTagBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SubCategoryViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class SubCategoryViewHolder(private val binding: RowSubTagBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val category = getItem(position)
            binding.subTagName.text = category.name
            if (category.selected) {
                binding.subTagName.setTextColor(
                    ContextCompat.getColor(
                        binding.root.context,
                        R.color.white
                    )
                )
                binding.subTagName.setBackgroundResource(R.drawable.bg_row_sub_tags_selected_2)
            } else {
                binding.subTagName.setTextColor(
                    ContextCompat.getColor(
                        binding.root.context,
                        R.color.color_sub_text_not_selected
                    )
                )
                binding.subTagName.setBackgroundResource(R.drawable.bg_row_sub_tags_2)
            }
            binding.root.setOnClickListener {
                onClick(category)
                selectSubTag(position)
            }
        }
    }

    fun selectSubTag(position: Int) {
        try {
            allItems.forEach {
                it.selected = false
            }
            allItems[position].selected = true
            notifyDataSetChanged()
        } catch (e: Exception) {
        }
    }

    fun unSelectAllTags(){
        try {
            allItems.forEach {
                it.selected = false
            }
        }catch (e : Exception){

        }
    }

}
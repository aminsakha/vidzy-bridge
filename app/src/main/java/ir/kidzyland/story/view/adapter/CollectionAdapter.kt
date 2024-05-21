package ir.kidzyland.story.view.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowSubTagBinding
import ir.kidzyland.story.model.CollectionModel

class CollectionAdapter(
    objects: MutableList<CollectionModel>,
    val onClick: (CollectionModel) -> Unit
) :
    BaseRecyclerAdapter<CollectionModel, CollectionAdapter.CollectionViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CollectionViewHolder(RowSubTagBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CollectionViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class CollectionViewHolder(private val binding: RowSubTagBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val collection = getItem(position)
            binding.subTagName.text = collection.persianName
            if (collection.selected) {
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
                binding.subTagName.setBackgroundResource(R.drawable.bg_row_sub_tags)
            }
            binding.root.setOnClickListener {
                onClick(collection)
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

    fun unSelectAllTags() {
        try {
            allItems.forEach {
                it.selected = false
            }
        } catch (e: Exception) {

        }
    }

}
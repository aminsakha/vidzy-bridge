package ir.kidzyland.story.view.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowAgeRangeBinding

class AgeRangeAdapter(private val context: Context,
                      private var zoomSelectedItem : Boolean? = false,
                      objects: MutableList<Int>, val onClick: (Int) -> Unit) :
    BaseRecyclerAdapter<Int, AgeRangeAdapter.AgeRangeViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AgeRangeViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return AgeRangeViewHolder(RowAgeRangeBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: AgeRangeViewHolder, position: Int) {
        holder.bind(getItem(position), position)

        if (zoomSelectedItem!!){
            // Apply scaling based on selection
            if (position == selectedPosition) {
                holder.itemView.scaleX = 1.2f // Make the selected item 10% wider
                holder.itemView.scaleY = 1.2f // Make the selected item 10% taller
            } else {
                holder.itemView.scaleX = 1f // Reset scale for unselected items
                holder.itemView.scaleY = 1f
            }
        }
    }

    inner class AgeRangeViewHolder(private val binding: RowAgeRangeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(age: Int, position: Int) {

            binding.txtAge.text = if (age == 11) "+" else age.toString()

            if (position == selectedPosition) {
                binding.txtAge.setBackgroundResource(R.drawable.bg_age_range_selected)
                binding.txtAge.setTextColor(Color.WHITE)
            } else {
                binding.txtAge.setBackgroundResource(R.drawable.bg_age_range)
                binding.txtAge.setTextColor(context.resources.getColor(R.color.color_accent))
            }

            binding.txtAge.setOnClickListener {
                changeSelectedPosition(position)
                onClick(age)
            }
        }
    }

    fun setCurrentAge(currentAge: Int): Int {
        val age = if (currentAge > 10) 11 else currentAge
        val currentIndex = findCurrentAgePosition(age)
        changeSelectedPosition(currentIndex)
        return currentIndex
    }

    private fun findCurrentAgePosition(currentAge: Int): Int {
        allItems.forEachIndexed { index, age ->
            if (age == currentAge)
                return index
        }
        return -1
    }

    private fun changeSelectedPosition(newPosition: Int) {
        val lastSelected = selectedPosition
        selectedPosition = newPosition

        notifyItemChanged(lastSelected)
        notifyItemChanged(selectedPosition)
    }

}
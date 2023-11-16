package ir.kidzyland.story.view.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowAgeRangeBinding

class AgeRangeAdapter(objects: MutableList<Int>, val onClick: (Int) -> Unit) :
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
            }

            binding.txtAge.setOnClickListener {
                changeSelectedPosition(position)
                onClick(age)
            }
        }
    }

    fun setCurrentAge(currentAge: Int): Int {
        val currentIndex = findCurrentAgePosition(currentAge)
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
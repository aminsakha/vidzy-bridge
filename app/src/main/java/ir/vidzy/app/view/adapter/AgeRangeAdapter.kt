package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowAgeRangeBinding
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener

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
            binding.age = age
            binding.executePendingBindings()

            if (position == selectedPosition) {
                binding.txtAge.setBackgroundResource(R.drawable.bg_edit_profile_age_selected)
                binding.txtAge.setTextColor(binding.root.context.resources.getColor(R.color.white))

            } else {
                binding.txtAge.setBackgroundResource(R.drawable.bg_row_age_range_hover)
                binding.txtAge.setTextColor(binding.root.context.resources.getColor(R.color.primary_color_purple_500))
            }

            binding.txtAge.setTvFocusableChange()
            binding.txtAge.setVidzyClickListener {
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
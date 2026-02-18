package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowSerialBinding
import ir.vidzy.app.model.SeasonUiModel
import ir.vidzy.app.util.extension.setVidzyClickListener


class SerialAdapter(objects: MutableList<SeasonUiModel>, val onClick: (SeasonUiModel) -> Unit) :
    BaseRecyclerAdapter<SeasonUiModel, SerialAdapter.CategoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CategoryViewHolder(RowSerialBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class CategoryViewHolder(private val binding: RowSerialBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(season: SeasonUiModel) {
            binding.season = season
            binding.executePendingBindings()
            val serialName = season.getSerialName()
            val seasonName = season.getSeasonName()
            binding.serialNameTextView.text = serialName
            binding.serialNameTextView.setSelected(true)
            binding.seasonNameTextView.text = seasonName

            binding.root.setVidzyClickListener {
                onClick(season)
            }

        }
    }
}
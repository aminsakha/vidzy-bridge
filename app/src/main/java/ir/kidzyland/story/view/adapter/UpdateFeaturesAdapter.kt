package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.databinding.RowUpdateFeatureBinding
import ir.kidzyland.story.view.adapter.basaAdapter.BaseRecyclerAdapter

class UpdateFeaturesAdapter(features: MutableList<String>) :
    BaseRecyclerAdapter<String, UpdateFeaturesAdapter.UpdateFeatureViewHolder>(features) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UpdateFeatureViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return UpdateFeatureViewHolder(RowUpdateFeatureBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: UpdateFeatureViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UpdateFeatureViewHolder(private val binding: RowUpdateFeatureBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(feature: String) {
            binding.feature = feature
            binding.executePendingBindings()
        }
    }
}

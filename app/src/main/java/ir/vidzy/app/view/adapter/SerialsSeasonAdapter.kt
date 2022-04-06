package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowSeasonBinding
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.VideoModel


class SerialsSeasonAdapter (objects: MutableList<SeasonModel>, val onClick: (VideoModel) -> Unit) :
    BaseRecyclerAdapter<SeasonModel, SerialsSeasonAdapter.CategoryViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CategoryViewHolder(RowSeasonBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class CategoryViewHolder(private val binding: RowSeasonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(season: SeasonModel) {
            binding.season = season
            binding.executePendingBindings()
            binding.videoList.layoutManager = LinearLayoutManager(binding.videoList.context, LinearLayoutManager.HORIZONTAL, false)
            binding.videoList.setHasFixedSize(true)
            val adapter = HorizontalVideoListAdapter(season.episodes!!.toMutableList()) { video ->
                onClick(video)
            }
            binding.videoList.adapter = adapter
        }
    }

    fun updateSubscriptionStatus() {
        allItems.forEach {
            it.episodes?.forEach { video ->
                video.hasSubscription = true
            }
        }
        notifyItemRangeChanged(0, itemCount)
    }
}
package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowCategoryBinding
import ir.vidzy.app.model.VideoListModel
import ir.vidzy.app.model.VideoModel


class CategoryVideosAdapter (objects: MutableList<VideoListModel>, val onClick: (VideoModel) -> Unit) :
    BaseRecyclerAdapter<VideoListModel, CategoryVideosAdapter.CategoryViewHolder>(objects) {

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

        fun bind(videoList: VideoListModel) {
            binding.videos = videoList
            binding.executePendingBindings()
            binding.videoList.layoutManager = LinearLayoutManager(binding.videoList.context, LinearLayoutManager.HORIZONTAL, true)
            binding.videoList.setHasFixedSize(true)
            val adapter = HorizontalVideoListAdapter(videoList.videos) { video ->
                onClick(video)
            }
            binding.videoList.adapter = adapter
        }
    }
}
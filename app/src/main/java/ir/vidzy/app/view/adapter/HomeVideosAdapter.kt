package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowHomeVideosBinding
import ir.vidzy.app.model.VideoListModel
import ir.vidzy.app.model.VideoModel

class HomeVideosAdapter (objects: MutableList<VideoListModel>, val onClick: (VideoModel) -> Unit) :
    BaseRecyclerAdapter<VideoListModel, HomeVideosAdapter.VideoListViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return VideoListViewHolder(RowHomeVideosBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: VideoListViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class VideoListViewHolder(private val binding: RowHomeVideosBinding) :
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
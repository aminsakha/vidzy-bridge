package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowVideoBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners

class HorizontalVideoListAdapter (objects: MutableList<VideoModel>, val onClick: (VideoModel) -> Unit) :
    BaseRecyclerAdapter<VideoModel, HorizontalVideoListAdapter.VideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    private var imageCorner: Int = 12

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        if (!::inflater.isInitialized){
            inflater = LayoutInflater.from(parent.context)
            imageCorner = parent.context.resources.getDimensionPixelSize(R.dimen.home_video_row_image_corner_radius)
        }

        return VideoViewHolder(RowVideoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class VideoViewHolder(private val binding: RowVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoModel) {
            binding.video = video
            binding.executePendingBindings()
            binding.txtTitle.isSelected = true
            binding.videoPicture.loadImageWithRoundedCorners(video.imageHash, imageCorner)
            binding.parent.setOnClickListener { onClick(video) }
        }
    }

}
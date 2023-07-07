package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowRelativeVideoBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener

class RelativeVideosAdapter(objects: MutableList<VideoModel>, val onClick: (VideoModel) -> Unit) :
    BaseRecyclerAdapter<VideoModel, RelativeVideosAdapter.RelativeVideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    private var imageCorner: Int = 12

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RelativeVideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
            imageCorner =
                parent.context.resources.getDimensionPixelSize(R.dimen.single_video_row_image_corner_radius)
        }

        return RelativeVideoViewHolder(RowRelativeVideoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RelativeVideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class RelativeVideoViewHolder(private val binding: RowRelativeVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoModel) {
            binding.video = video
            binding.executePendingBindings()
            binding.parent.setTvFocusableChange()
            binding.parent.setVidzyClickListener { onClick(video) }
        }
    }

}
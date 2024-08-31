package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowVideoBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show

class HorizontalVideoListAdapter(
    objects: MutableList<VideoModel>,
    val onClick: (VideoModel) -> Unit
) :
    BaseRecyclerAdapter<VideoModel, HorizontalVideoListAdapter.VideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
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
            binding.parent.setVidzyClickListener { onClick(video) }
            binding.parent.setTvFocusableChange()

            if (video.isEpisodeOrSeason()) {
                binding.txtSubTitle.show()
                binding.txtTitle.text = video.getVideoName()
                binding.txtSubTitle.text = video.getVideoDetail()

            } else {
                binding.txtSubTitle.gone()
            }
        }
    }

}
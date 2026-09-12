package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowVideoBinding
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.loadAdjustable
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setVidzyClickListener

class HorizontalVideoListAdapter(
    objects: MutableList<VideoUiModel>,
    val onClick: (VideoUiModel) -> Unit,
) : BaseRecyclerAdapter<VideoUiModel, HorizontalVideoListAdapter.VideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return VideoViewHolder(RowVideoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class VideoViewHolder(private val binding: RowVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoUiModel, position: Int) {
            binding.parent.setVidzyClickListener { onClick(video) }

            // this item is the last item
            if (position == itemCount - 1) {
                val margin =
                    binding.root.context.resources
                        .getDimension(R.dimen.margin_padding_normal)
                        .toInt()
                binding.root.setMargins(leftMarginPx = margin)
            }

            binding.txtTitle.text = video.title
            binding.txtTitle.setSelected(true)
            binding.videoPicture.apply {
                loadAdjustable(
                    video.image,
                    context.resources.getDimension(R.dimen.home_video_row_image_corner_radius)
                        .toInt()
                )
            }
        }
    }
}

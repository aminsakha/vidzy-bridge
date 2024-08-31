package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowGridVideoBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener

class GridVideoListAdapter(
    val itemWidth: Int, objects: MutableList<VideoModel>,
    val onClick: (VideoModel) -> Unit,
    val isSeasonAdapter: Boolean = false
) :
    BaseRecyclerAdapter<VideoModel, GridVideoListAdapter.SearchVideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchVideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return SearchVideoViewHolder(RowGridVideoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SearchVideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class SearchVideoViewHolder(private val binding: RowGridVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoModel) {
            if (isSeasonAdapter) {
                val title = video.getVideoEpisode()
                binding.txtTitle.text = title
                binding.txtSubTitle.gone()
            } else {
                val name = video.getVideoName()
                val detail = video.getVideoDetail()
                if (name == video.title) {
                    binding.txtSubTitle.gone()
                    binding.txtTitle.text = video.title
                } else {
                    binding.txtSubTitle.text = detail
                    binding.txtTitle.text = name
                }
            }
            binding.video = video
            binding.executePendingBindings()
            binding.parent.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 3F) / 5F).toInt()
            binding.parent.setVidzyClickListener { onClick(video) }
            binding.parent.setTvFocusableChange()
        }
    }
}
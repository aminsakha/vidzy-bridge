package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowHomeVideosBinding
import ir.vidzy.app.model.VideoGroupModel
import ir.vidzy.app.model.VideoModel

class HomeVideosAdapter(objects: MutableList<VideoGroupModel>, val onClick: (VideoModel) -> Unit) :
    BaseRecyclerAdapter<VideoGroupModel, HomeVideosAdapter.VideoListViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoListViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return VideoListViewHolder(RowHomeVideosBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: VideoListViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }


    inner class VideoListViewHolder(private val binding: RowHomeVideosBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(videoGroupModel: VideoGroupModel, position: Int) {
            binding.videoGroup = videoGroupModel
            binding.executePendingBindings()
            binding.videoList.apply {
                layoutManager = LinearLayoutManager(
                    binding.videoList.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                itemAnimator = null
                itemAnimator?.changeDuration = 0
                setHasFixedSize(true)
                val horizontalAdapter =
                    HorizontalVideoListAdapter(videoGroupModel.items.toMutableList()) { video ->
                        onClick(video)
                    }
                adapter = horizontalAdapter
            }

            if (position == 0) {
                binding.txtListHeader.setPadding(
                    0, binding.txtListHeader.context.resources.getDimensionPixelSize(
                        R.dimen.home_video_list_padding_top
                    ), 0, 0
                )
            } else {
                binding.txtListHeader.setPadding(0, 0, 0, 0)
            }
        }
    }

    fun updateSubscriptionStatus() {
        allItems.forEach {
            it.items.forEach { video ->
                video.hasSubscription = true
            }
        }
        notifyItemRangeChanged(0, itemCount)
    }
}
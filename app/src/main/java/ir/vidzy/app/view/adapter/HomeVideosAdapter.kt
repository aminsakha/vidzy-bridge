package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowHomeVideosBinding
import ir.vidzy.app.mappers.toVideoModel
import ir.vidzy.app.model.HomeGroupModel
import ir.vidzy.app.model.HomeModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.domain.model.ProductType


class HomeVideosAdapter(
    objects: MutableList<HomeGroupModel>,
    val onBannerClick: (HomeModel) -> Unit,
    val onVideoClick: (VideoModel) -> Unit
) :
    BaseRecyclerAdapter<HomeGroupModel, RecyclerView.ViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    lateinit var myLayoutManager: LinearLayoutManager

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        myLayoutManager = LinearLayoutManager(
            parent.context,
            LinearLayoutManager.HORIZONTAL,
            true
        )
        return VideoListViewHolder(RowHomeVideosBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is VideoListViewHolder)
            holder.bind(getItem(position), position)
    }

    private fun isBanner(position: Int): Boolean {
        if (getItem(position).items[0]?.type == ProductType.Banner) {
            return true
        }
        return false
    }


    inner class VideoListViewHolder(private val binding: RowHomeVideosBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(videoGroupModel: HomeGroupModel, position: Int) {
            binding.videoGroup = videoGroupModel
            binding.executePendingBindings()

            if (!isBanner(position)) {
                binding.videoList.apply {
                    layoutManager = myLayoutManager
                    itemAnimator = null
                    itemAnimator?.changeDuration = 0
                    setHasFixedSize(true)
                    val horizontalAdapter =
                        HorizontalVideoListAdapter(videoGroupModel.items.map { item -> item.toVideoModel() }
                            .toMutableList()) { video ->
                            onVideoClick(video)
                        }
                    adapter = horizontalAdapter
                }
            } else {
                // banner list
                binding.txtListHeader.visibility = View.INVISIBLE

                binding.videoList.apply {
                    layoutManager = myLayoutManager
                    itemAnimator = null
                    itemAnimator?.changeDuration = 0
                    setHasFixedSize(true)
                    val horizontalAdapter =
                        HorizontalBannerAdapter(videoGroupModel.items) { banner ->
                            onBannerClick(banner)
                        }
                    adapter = horizontalAdapter
                }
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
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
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
                    layoutManager = LinearLayoutManager(
                        binding.videoList.context,
                        LinearLayoutManager.HORIZONTAL,
                        true
                    )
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
                //
                binding.txtListHeader.visibility = View.GONE

                val layoutParams = (binding.root?.layoutParams as? ViewGroup.MarginLayoutParams)
                layoutParams?.setMargins(
                    0,
                    binding.root.resources.getDimensionPixelSize(R.dimen.margin_padding_xxNormal),
                    0,
                    0
                )
                binding.root?.layoutParams = layoutParams

                binding.videoList.apply {
                    layoutManager = LinearLayoutManager(
                        binding.videoList.context,
                        LinearLayoutManager.HORIZONTAL,
                        true
                    )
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
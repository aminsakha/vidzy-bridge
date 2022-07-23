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
import kotlinx.android.synthetic.main.activity_main.*


class HomeVideosAdapter(
    objects: MutableList<HomeGroupModel>,
    val onBannerClick: (HomeModel) -> Unit,
    val onVideoClick: (VideoModel) -> Unit,
    val scrolledToEndBannerList: () -> Unit
) :
    BaseRecyclerAdapter<HomeGroupModel, RecyclerView.ViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    val viewPool =  RecyclerView.RecycledViewPool();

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


    inner class VideoListViewHolder(private val binding: RowHomeVideosBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(videoGroupModel: HomeGroupModel, position: Int) {
            binding.videoGroup = videoGroupModel
            binding.executePendingBindings()

            if (!videoGroupModel.isBannerGroup()) {
                binding.videoList.apply {
                    layoutManager = LinearLayoutManager(
                        binding.root.context,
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
                binding.videoList.setItemViewCacheSize(20)
                binding.videoList.setRecycledViewPool(viewPool)
            } else {
                // banner list
                binding.txtListHeader.visibility = View.GONE

                binding.videoList.apply {
                    layoutManager = LinearLayoutManager(
                        binding.root.context,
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
                binding.videoList.setItemViewCacheSize(20)
                binding.videoList.setRecycledViewPool(viewPool)

                binding.videoList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)

                        if (!recyclerView.canScrollVertically(1) && dy > 0) {
                            //send event to firebase
                            scrolledToEndBannerList()
                        }
                    }
                })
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
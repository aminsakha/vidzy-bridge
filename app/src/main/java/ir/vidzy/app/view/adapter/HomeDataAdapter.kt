package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowHomeBannersBinding
import ir.vidzy.app.databinding.RowHomeVideosBinding
import ir.vidzy.app.model.HomeGroupUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toCharacter
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.model.toVideoModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.runtime.RuntimeConfig
import org.imaginativeworld.whynotimagecarousel.listener.CarouselListener
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem

class HomeDataAdapter(
    objects: MutableList<HomeGroupUiModel>,
    val onVideoClick: (VideoUiModel) -> Unit,
    val onCharacterClick: (String) -> Unit,
    val onBannerClick: (String) -> Unit,
    val onMoreItemClick: (HomeGroupUiModel) -> Unit,
) : BaseRecyclerAdapter<HomeGroupUiModel, RecyclerView.ViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    private val BANNER_TYPE = 0
    private val ITEM_TYPE = 1

    override fun getItemViewType(position: Int): Int {
        return when (allItems[position].type) {
            HomeProductType.Banners -> {
                BANNER_TYPE
            }

            else -> {
                ITEM_TYPE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return when (viewType) {
            BANNER_TYPE -> {
                BannerListViewHolder(RowHomeBannersBinding.inflate(inflater, parent, false))
            }

            else -> {
                VideoListViewHolder(RowHomeVideosBinding.inflate(inflater, parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (allItems[position].type) {
            HomeProductType.Banners -> {
                (holder as BannerListViewHolder).bind(getItem(position))
            }

            else -> {
                (holder as VideoListViewHolder).bind(getItem(position))
            }
        }
    }

    inner class BannerListViewHolder(private val binding: RowHomeBannersBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(videoGroupModel: HomeGroupUiModel) {

            val bannerList = mutableListOf<CarouselItem>()
            for (videoGroup in videoGroupModel.items) {
                val imageHash =
                    if (!videoGroup.image.isNullOrEmpty()) videoGroup.image else videoGroup.gifHash
                if (isPlayable(videoGroup.link))
                    bannerList.add(
                        // FIXME: مپ در مدل تو فانشن مپر
                        CarouselItem(
                            imageUrl = RuntimeConfig.env.imageBaseUrl + imageHash,
                            caption = videoGroup.link,
                        )
                    )
            }
            binding.bannersList.setData(bannerList)

            binding.playBannerHolder?.setVidzyClickListener {
                binding.bannersList.apply {
                    val item = getData()?.get(currentPosition)
                    item?.caption?.let { onBannerClick(it) }
                }
            }

            binding.bannersList.carouselListener =
                object : CarouselListener {
                    override fun onClick(position: Int, carouselItem: CarouselItem) {
                        carouselItem.caption?.let { onBannerClick(it) }
                    }

                    override fun onLongClick(position: Int, dataObject: CarouselItem) {
                        // ...
                    }
                }
        }

        private fun isPlayable(url: String?): Boolean {
            return url?.contains("films") ?: kotlin.run { false }
        }
    }

    inner class VideoListViewHolder(private val binding: RowHomeVideosBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(videoGroupModel: HomeGroupUiModel) {
            binding.root.setTvFocusableChange()
            if (!videoGroupModel.isCharacterGroup()) {
                binding.videoGroup = videoGroupModel
                binding.executePendingBindings()

                val shouldShowMore = videoGroupModel.supportsShowMore()
                if (shouldShowMore) {
                    binding.moreItemsIcon.show()
                    binding.moreItemsTextView.show()
                } else {
                    binding.moreItemsIcon.gone()
                    binding.moreItemsTextView.gone()
                }

                binding.moreItemsIcon.setVidzyClickListener { onMoreItemClick(videoGroupModel) }

                binding.moreItemsTextView.setVidzyClickListener { onMoreItemClick(videoGroupModel) }

                binding.videoList.apply {
                    layoutManager =
                        LinearLayoutManager(
                            binding.root.context,
                            LinearLayoutManager.HORIZONTAL,
                            true,
                        )
                    itemAnimator = null
                    itemAnimator?.changeDuration = 0
                    setHasFixedSize(true)
                    val horizontalAdapter =
                        HorizontalVideoListAdapter(
                            videoGroupModel.items
                                .map { item -> item.toVideoModel() }
                                .toMutableList()
                        ) { video ->
                            onVideoClick(video)
                        }
                    adapter = horizontalAdapter
                }
                binding.videoList.setItemViewCacheSize(20)
                if (!videoGroupModel.categoryImageHash.isNullOrEmpty()) {
                    binding.tittleIconImageView.show()
                    binding.tittleIconImageView.loadImage(videoGroupModel.categoryImageHash)
                } else binding.tittleIconImageView.gone()
            } else {
                binding.moreItemsIcon.gone()
                binding.moreItemsTextView.gone()
                binding.tittleIconImageView.gone()
                binding.txtListHeader.gone()
                binding.videoList.apply {
                    layoutManager =
                        LinearLayoutManager(
                            binding.root.context,
                            LinearLayoutManager.HORIZONTAL,
                            true,
                        )
                    itemAnimator = null
                    itemAnimator?.changeDuration = 0
                    setHasFixedSize(true)
                    adapter =
                        CharactersAdapter(
                            videoGroupModel.items
                                .map { item -> item.toCharacter().toPresentation() }
                                .toMutableList(),
                            onClick = { onCharacterClick(it.title) },
                        )
                }
            }
        }
    }
}

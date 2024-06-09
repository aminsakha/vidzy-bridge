package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowHomeVideosBinding
import ir.vidzy.app.mappers.toCharacter
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.mappers.toVideoModel
import ir.vidzy.app.model.HomeGroupModel
import ir.vidzy.app.model.HomeModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.domain.model.ProductType
import kotlinx.android.synthetic.main.activity_main.*


class HomeVideosAdapter(
    objects: MutableList<HomeGroupModel>,
    val onVideoClick: (VideoModel) -> Unit,
    val onCharacterClick: (String) -> Unit,
    val onMoreItemClick: (String) -> Unit,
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


    inner class VideoListViewHolder(private val binding: RowHomeVideosBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(videoGroupModel: HomeGroupModel, position: Int) {
            if (!videoGroupModel.isCharacterGroup()) {
                binding.videoGroup = videoGroupModel
                binding.executePendingBindings()

                binding.moreItemsIcon.setVidzyClickListener {
                    onMoreItemClick(videoGroupModel.title)
                }

                binding.moreItemsTextView.setVidzyClickListener {
                    onMoreItemClick(videoGroupModel.title)
                }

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
                if (!videoGroupModel.isFilmOrSerialGroup()) {
                    binding.moreItemsIcon.gone()
                    binding.moreItemsTextView.gone()
                }
            } else {
                binding.moreItemsIcon.gone()
                binding.moreItemsTextView.gone()
                binding.txtListHeader.gone()
                binding.videoList.apply {
                    layoutManager = LinearLayoutManager(
                        binding.root.context,
                        LinearLayoutManager.HORIZONTAL,
                        true
                    )
                    itemAnimator = null
                    itemAnimator?.changeDuration = 0
                    setHasFixedSize(true)
                    adapter =
                        CharactersAdapter(videoGroupModel.items.map { item ->
                            item.toCharacter().toPresentation()
                        }
                            .toMutableList(), onClick = {
                            onCharacterClick(it.title)
                        })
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
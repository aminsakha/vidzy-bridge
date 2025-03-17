package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowHomeVideosBinding
import ir.vidzy.app.mappers.toCharacter
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.mappers.toVideoModel
import ir.vidzy.app.model.HomeGroupModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show


class HomeVideosAdapter(
    objects: MutableList<HomeGroupModel>,
    val onVideoClick: (VideoModel) -> Unit,
    val onCharacterClick: (String) -> Unit,
    val onMoreItemClick: (HomeGroupModel) -> Unit,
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
                    onMoreItemClick(videoGroupModel)
                }

                binding.moreItemsTextView.setVidzyClickListener {
                    onMoreItemClick(videoGroupModel)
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
                if (!videoGroupModel.categoryImageHash.isNullOrEmpty()) {
                    binding.tittleIconImageView.show()
                    binding.tittleIconImageView.loadImage(videoGroupModel.categoryImageHash)
                } else
                    binding.tittleIconImageView.gone()
            } else {
                binding.moreItemsIcon.gone()
                binding.moreItemsTextView.gone()
                binding.tittleIconImageView.gone()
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


}
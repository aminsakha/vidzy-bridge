package ir.vidzy.app.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowCollectionVideoBinding
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.GlideApp
import ir.vidzy.app.util.extension.setVidzyClickListener

class CollectionListAdapter(
    val itemWidth: Int, objects: MutableList<VideoUiModel>,
    val onClick: (VideoUiModel) -> Unit,
    val context: Context
) :
    BaseRecyclerAdapter<VideoUiModel, CollectionListAdapter.SearchVideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater
    lateinit var binding: RowCollectionVideoBinding


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchVideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        binding = RowCollectionVideoBinding.inflate(inflater, parent, false)

        return SearchVideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SearchVideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: SearchVideoViewHolder) {
        super.onViewRecycled(holder)
        if (::binding.isInitialized)
            GlideApp.with(context).clear(binding.videoPicture)
    }


    inner class SearchVideoViewHolder(private val binding: RowCollectionVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(serial: VideoUiModel) {
            binding.collection = serial
            binding.executePendingBindings()
            binding.pictureHolder.layoutParams.width = itemWidth
            binding.pictureHolder.layoutParams.height = ((itemWidth * 4F) / 5F).toInt()
            binding.pictureHolder.setVidzyClickListener { onClick(serial) }
            binding.root.setVidzyClickListener { onClick(serial) }
        }
    }

}
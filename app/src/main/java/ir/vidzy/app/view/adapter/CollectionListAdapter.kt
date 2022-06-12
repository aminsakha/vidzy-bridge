package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowCollectionVideoBinding
import ir.vidzy.app.databinding.RowGridVideoBinding
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.setVidzyClickListener

class CollectionListAdapter (
    val itemWidth: Int, objects: MutableList<SerialModel>,
    val onClick: (SerialModel) -> Unit,
    private var isSubsActivated: Boolean = false
) :
    BaseRecyclerAdapter<SerialModel, CollectionListAdapter.SearchVideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchVideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return SearchVideoViewHolder(RowCollectionVideoBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SearchVideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class SearchVideoViewHolder(private val binding: RowCollectionVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(serial: SerialModel) {
            binding.collection = serial
            binding.executePendingBindings()
            binding.parent.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 4F) / 5F).toInt()
            binding.parent.setVidzyClickListener { onClick(serial) }
        }
    }

    fun updateSubscriptionStatus() {
        isSubsActivated = true
        notifyItemRangeChanged(0, itemCount)
    }
}
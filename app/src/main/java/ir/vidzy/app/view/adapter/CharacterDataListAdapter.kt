package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowCharacterVideoItemBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.setVidzyClickListener

class CharacterDataListAdapter(
    val itemWidth: Int, objects: MutableList<VideoModel>,
    val onClick: (VideoModel) -> Unit,
) :
    BaseRecyclerAdapter<VideoModel, CharacterDataListAdapter.CharacterVideoViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterVideoViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CharacterVideoViewHolder(
            RowCharacterVideoItemBinding.inflate(
                inflater,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: CharacterVideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class CharacterVideoViewHolder(private val binding: RowCharacterVideoItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoModel) {
            binding.video = video
            binding.executePendingBindings()
            binding.parent.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 4F) / 5F).toInt()
            binding.parent.setVidzyClickListener { onClick(video) }
        }
    }
}
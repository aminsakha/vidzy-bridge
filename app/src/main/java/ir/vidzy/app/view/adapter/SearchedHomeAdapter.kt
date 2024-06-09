package ir.vidzy.app.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowFilmItemBinding
import ir.vidzy.app.databinding.RowSearchedVideoItemBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.GlideApp
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener

class SearchedHomeAdapter(
    val itemWidth: Int,
    objects: MutableList<VideoModel>,
    val onClick: (VideoModel) -> Unit,
    val context: Context
) :
    BaseRecyclerAdapter<VideoModel, SearchedHomeAdapter.FilmViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    lateinit var binding: RowSearchedVideoItemBinding

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        binding = RowSearchedVideoItemBinding.inflate(inflater, parent, false)
        return FilmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class FilmViewHolder(private val binding: RowSearchedVideoItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoModel) {
            binding.film = video
            binding.videoPicture.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 54F) / 100F).toInt()

            binding.nameTextView.setSelected(true)

            if (video.isCollection())
                binding.tittleTextView.text = "مجموعه : "
            else
                binding.tittleTextView.text = "سینمایی :"

            binding.executePendingBindings()
            binding.root.setTvFocusableChange()
            binding.root.setVidzyClickListener { onClick(video) }
        }
    }

    override fun onViewRecycled(holder: FilmViewHolder) {
        super.onViewRecycled(holder)

        if (::binding.isInitialized)
            GlideApp.with(context).clear(binding.videoPicture)

    }

}
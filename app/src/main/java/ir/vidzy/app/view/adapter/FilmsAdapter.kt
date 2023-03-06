package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowFilmItemBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.setVidzyClickListener

class FilmsAdapter(
    val itemWidth: Int,
    objects: MutableList<VideoModel>,
    val onClick: (VideoModel) -> Unit
) :
    BaseRecyclerAdapter<VideoModel, FilmsAdapter.FilmViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return FilmViewHolder(RowFilmItemBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class FilmViewHolder(private val binding: RowFilmItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(film: VideoModel) {
            binding.film = film
            binding.videoPicture.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 54F) / 100F).toInt()

            binding.durationTextView.text = "${film.duration} دقیقه "

            binding.executePendingBindings()
            binding.root.setVidzyClickListener { onClick(film) }
        }
    }

}
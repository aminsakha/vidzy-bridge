package ir.vidzy.app.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowFilmItemBinding
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.loadAdjustable
import ir.vidzy.app.util.extension.setVidzyClickListener

class FilmsAdapter(
    val itemWidth: Int,
    objects: MutableList<VideoUiModel>,
    val onClick: (VideoUiModel) -> Unit,
    val context: Context,
) : BaseRecyclerAdapter<VideoUiModel, FilmsAdapter.FilmViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    lateinit var binding: RowFilmItemBinding

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        binding = RowFilmItemBinding.inflate(inflater, parent, false)
        return FilmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FilmViewHolder(private val binding: RowFilmItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(film: VideoUiModel) {
            binding.videoPicture.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 54F) / 100F).toInt()

            binding.nameTextView.setSelected(true)
            binding.root.setVidzyClickListener { onClick(film) }
            binding.videoPicture.loadAdjustable(
                film.image,
                context.resources.getDimension(R.dimen.home_video_row_image_corner_radius).toInt()
            )
            binding.nameTextView.text = film.title
        }
    }

    override fun onViewRecycled(holder: FilmViewHolder) {
        super.onViewRecycled(holder)

        if (::binding.isInitialized) Glide.with(context).clear(binding.videoPicture)
    }
}

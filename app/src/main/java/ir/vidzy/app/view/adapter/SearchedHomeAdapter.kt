package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowSearchedVideoItemBinding
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.loadAdjustable
import ir.vidzy.app.util.extension.setVidzyClickListener

class SearchedHomeAdapter(
    val itemWidth: Int,
    objects: MutableList<VideoUiModel>,
    val onClick: (VideoUiModel) -> Unit,
) : BaseRecyclerAdapter<VideoUiModel, SearchedHomeAdapter.FilmViewHolder>(objects) {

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

        fun bind(video: VideoUiModel) {
            binding.videoPicture.layoutParams.width = itemWidth
            binding.videoPicture.layoutParams.height = ((itemWidth * 54F) / 100F).toInt()

            val context = binding.root.context

            binding.nameTextView.setSelected(true)
            binding.nameTextView.text = video.title
            binding.videoPicture.apply {
                loadAdjustable(
                    video.image,
                    context.resources.getDimension(R.dimen.home_video_row_image_corner_radius)
                        .toInt()
                )
            }

            if (video.isCollection())
                binding.tittleTextView.text =
                    context.getString(R.string.fragment_home_serial_searched_prefix)
            else
                binding.tittleTextView.text =
                    context.getString(R.string.fragment_home_movie_searched_prefix)

            binding.root.setVidzyClickListener { onClick(video) }
        }
    }

    override fun onViewRecycled(holder: FilmViewHolder) {
        super.onViewRecycled(holder)

        if (::binding.isInitialized) Glide.with(binding.root.context).clear(binding.videoPicture)
    }
}

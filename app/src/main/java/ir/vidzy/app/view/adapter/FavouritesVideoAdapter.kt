package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowFavouriteVideoBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.widget.FavouritesDiffCallBack
import ir.vidzy.domain.model.Video


class FavouritesVideoAdapter(
    val objects: MutableList<Video>,
    val onItemClick: (Video, Int) -> Unit,
    val onRemoveClick: (Video, Int) -> Unit,
    val isActionNeed: Boolean = true
) :
    BaseRecyclerAdapter<Video, FavouritesVideoAdapter.DownloadViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    fun updateFavouritesListItems(employees: List<Video>) {
        val diffCallback = FavouritesDiffCallBack(this.objects, employees)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.objects.clear()
        this.objects.addAll(employees)
        diffResult.dispatchUpdatesTo(this)
    }


    fun getRecyclerviewList(): List<Video> {
        return objects.toList()
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return DownloadViewHolder(RowFavouriteVideoBinding.inflate(inflater, parent, false))
    }


    override fun onBindViewHolder(holder: DownloadViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class DownloadViewHolder(private val binding: RowFavouriteVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(video: Video, position: Int) {
            binding.video = video

            if (!isActionNeed)
                binding.deleteVideo.gone()
            else
                binding.deleteVideo.show()


            binding.deleteVideo.setTvFocusableChange()
            binding.deleteVideo.setVidzyClickListener {
                onRemoveClick(video, position)
            }

            binding.videoImageView.setTvFocusableChange()
            binding.videoImageView.setVidzyClickListener {
                onItemClick(video, position)
            }

            binding.downloadItemHolder.setTvFocusableChange()
            binding.downloadItemHolder.setVidzyClickListener {
                onItemClick(video, position)
            }

        }

    }

}
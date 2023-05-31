package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowFilmBannerItemBinding
import ir.vidzy.app.model.FilmBannerModel
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener

class FilmBannerAdapter (objects: MutableList<FilmBannerModel>, val onClick: (FilmBannerModel) -> Unit) :
    BaseRecyclerAdapter<FilmBannerModel, FilmBannerAdapter.BannerViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return BannerViewHolder(RowFilmBannerItemBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class BannerViewHolder(private val binding: RowFilmBannerItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(banner: FilmBannerModel) {
            binding.executePendingBindings()
            binding.root.setTvFocusableChange()
            binding.banner = banner
            binding.root.setVidzyClickListener { onClick(banner) }
        }
    }

}
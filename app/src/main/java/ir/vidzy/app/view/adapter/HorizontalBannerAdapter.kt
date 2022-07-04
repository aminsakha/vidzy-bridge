package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowHomeBannerBinding
import ir.vidzy.app.model.HomeModel
import ir.vidzy.app.util.extension.loadGif
import ir.vidzy.app.util.extension.setVidzyClickListener


class HorizontalBannerAdapter(
    objects: MutableList<HomeModel>,
    val onBannerClick: (HomeModel) -> Unit
) :
    BaseRecyclerAdapter<HomeModel, HorizontalBannerAdapter.BannerViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return BannerViewHolder(RowHomeBannerBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    inner class BannerViewHolder(private val binding: RowHomeBannerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(banner: HomeModel) {
            binding.banner = banner
            binding.executePendingBindings()
            if (!banner.gifHash.isNullOrEmpty())
                binding.bannerPicture.loadGif(
                    banner.gifHash,
                    binding.root.context.resources.getDimensionPixelOffset(R.dimen.home_video_row_bg_corner_radius)
                )
            binding.root.setVidzyClickListener { onBannerClick(banner) }
        }
    }



}
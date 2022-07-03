package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowHomeBannerBinding
import ir.vidzy.app.model.HomeModel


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
        holder.bind(getItem(position), position)
    }


    inner class BannerViewHolder(private val binding: RowHomeBannerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(banner: HomeModel, position: Int) {
            binding.banner = banner
            binding.executePendingBindings()
/*            if (position==0){
                binding.txtListHeader.setPadding(
                    0, binding.txtListHeader.context.resources.getDimensionPixelSize(
                        R.dimen.home_video_list_padding_top
                    ), 0, 0
                )
            }*/


            if (!banner.gifHash.isNullOrEmpty())
                binding.bannerPicture.loadGif(
                    banner.gifHash,
                    binding.root.context.resources.getDimensionPixelOffset(R.dimen.home_video_row_bg_corner_radius)
                )
            binding.root.setVidzyClickListener { onBannerClick(banner) }
        }
    }



}
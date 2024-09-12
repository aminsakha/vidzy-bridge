package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowAvatarListBinding
import ir.vidzy.app.model.AvatarsModel

class AvatarPagerAdapter(
    objects: MutableList<AvatarsModel>,
    private var currentAvatar: String?,
    private val columnNum: Int,
    private val onClick: (String) -> Unit
) :
    BaseRecyclerAdapter<AvatarsModel, AvatarPagerAdapter.AvatarPagerViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarPagerViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return AvatarPagerViewHolder(RowAvatarListBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: AvatarPagerViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class AvatarPagerViewHolder(private val binding: RowAvatarListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(avatarsModel: AvatarsModel, position: Int) {
            binding.avatarList.layoutManager = GridLayoutManager(binding.root.context, columnNum)
            binding.avatarList.itemAnimator = DefaultItemAnimator()
            binding.avatarList.setHasFixedSize(true)
            val adapter = GridAvatarsAdapter(position, avatarsModel.categoryAvatars, onClick)
            binding.avatarList.adapter = adapter
            currentAvatar?.let { adapter.setCurrentAvatar(it) }
        }
    }

    fun setCurrentAvatar(avatar: String) {
        currentAvatar = avatar
    }
}
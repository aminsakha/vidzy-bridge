package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.databinding.RowHorizontalAvatarBinding
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.loadCircleImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class HorizontalAvatarsAdapter(objects: MutableList<String>, val onClick: (String) -> Unit) :
    BaseRecyclerAdapter<String, HorizontalAvatarsAdapter.HorizontalAvatarViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    private var selectedAvatarListPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorizontalAvatarViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }
        return HorizontalAvatarViewHolder(
            RowHorizontalAvatarBinding.inflate(inflater)
        )
    }

    override fun onBindViewHolder(holder: HorizontalAvatarViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class HorizontalAvatarViewHolder(private val binding: RowHorizontalAvatarBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(avatar: String, position: Int) {
            binding.avatar.loadCircleImage(avatar)
            if (position == selectedAvatarListPosition)
                binding.selectedAvatar.show()
            else
                binding.selectedAvatar.gone()

            binding.avatarParent.setStoryClickListener {
                changeSelectedPosition(position)
                onClick(avatar)
            }
        }
    }

    fun setCurrentAvatar(currentAvatar: String): Int {
        val currentIndex = findCurrentAvatarPosition(currentAvatar)
        changeSelectedPosition(currentIndex)
        return currentIndex
    }

    private fun findCurrentAvatarPosition(currentAvatar: String): Int {
        allItems.forEachIndexed { index, avatar ->
            if (avatar == currentAvatar)
                return index
        }
        return -1
    }

    private fun changeSelectedPosition(newPosition: Int) {
        val lastSelected = selectedAvatarListPosition
        selectedAvatarListPosition = newPosition

        notifyItemChanged(lastSelected)
        notifyItemChanged(selectedAvatarListPosition)
    }

}
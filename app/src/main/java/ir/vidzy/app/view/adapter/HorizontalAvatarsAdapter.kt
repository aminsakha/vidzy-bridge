package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadCircleImage
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import kotlinx.android.synthetic.main.row_avatar_item.view.*

class HorizontalAvatarsAdapter (objects: MutableList<String>, val onClick: (String) -> Unit) :
    BaseRecyclerAdapter<String, HorizontalAvatarsAdapter.HorizontalAvatarViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    private var selectedAvatarListPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorizontalAvatarViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return HorizontalAvatarViewHolder(inflater.inflate(R.layout.row_horizontal_avatar, parent, false))
    }

    override fun onBindViewHolder(holder: HorizontalAvatarViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class HorizontalAvatarViewHolder(private val view: View) :
        RecyclerView.ViewHolder(view) {

        fun bind(avatar: String, position: Int) {

            view.avatar.loadCircleImage(avatar)

            if (position == selectedAvatarListPosition)
                view.selectedAvatar.show()
            else
                view.selectedAvatar.gone()

            view.avatarParent.setVidzyClickListener {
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
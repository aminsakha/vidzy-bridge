package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.util.extension.dpToPx
import kotlinx.android.synthetic.main.row_avatar_list.view.*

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

        return AvatarPagerViewHolder(inflater.inflate(R.layout.row_avatar_list, parent, false))
    }

    override fun onBindViewHolder(holder: AvatarPagerViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class AvatarPagerViewHolder(private val view: View) : RecyclerView.ViewHolder(view) {
        fun bind(avatarsModel: AvatarsModel, position: Int) {
            view.avatarList.layoutManager = GridLayoutManager(view.context, columnNum)
            view.avatarList.itemAnimator = DefaultItemAnimator()
            view.avatarList.setHasFixedSize(true)
            view.avatarList.setPadding(view.dpToPx(32),0,0,0)
            val adapter = GridAvatarsAdapter(position, avatarsModel.categoryAvatars, onClick)
            view.avatarList.adapter = adapter
            currentAvatar?.let { adapter.setCurrentAvatar(it) }
        }
    }

    fun setCurrentAvatar(avatar: String) {
        currentAvatar = avatar
    }
}
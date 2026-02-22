package ir.kidzyland.story.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowSwitchChildrenBinding
import ir.kidzyland.story.model.profile.UserUiModel
import ir.kidzyland.story.view.utils.extension.loadCircleImage

class SwitchChildrenAdapter(objects: MutableList<UserUiModel>, val onClick: (UserUiModel) -> Unit) :
    BaseRecyclerAdapter<UserUiModel, SwitchChildrenAdapter.DependentUsersViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DependentUsersViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return DependentUsersViewHolder(RowSwitchChildrenBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: DependentUsersViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class DependentUsersViewHolder(private val binding: RowSwitchChildrenBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val dependentUser = getItem(position)
            binding.dependentUser = dependentUser
            binding.dependentNickname.text = dependentUser.name
            binding.executePendingBindings()
            binding.dependentUserAvatar.loadCircleImage(
                imageUrl = dependentUser.avatar,
                placeholder = R.drawable.ic_placeholder_avatar,
            )
            binding.root.setOnClickListener { onClick(dependentUser) }
        }
    }
}

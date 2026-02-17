package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowSwitchChildrenBinding
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.setVidzyClickListener

class SwitchChildrenAdapter(
    objects: MutableList<UserUiModel>,
    val onClick: (UserUiModel) -> Unit
) :
    BaseRecyclerAdapter<UserUiModel, SwitchChildrenAdapter.SwitchUserViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SwitchUserViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return SwitchUserViewHolder(RowSwitchChildrenBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: SwitchUserViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class SwitchUserViewHolder(private val binding: RowSwitchChildrenBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val dependentUser = getItem(position)
            binding.dependentUser = dependentUser
            binding.executePendingBindings()
            binding.dependentUserAvatar.loadAvatar(dependentUser.avatar)
            binding.root.setVidzyClickListener {
                onClick(dependentUser)
            }
        }
    }


}
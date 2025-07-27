package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.kidzy.logger.Logger
import ir.vidzy.app.databinding.RowDependentUserBinding
import ir.vidzy.app.model.DependentUserModel
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.loadCircleImage
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener

class DependentUsersAdapter(
    objects: MutableList<DependentUserModel>,
    val onClick: (DependentUserModel) -> Unit
) :
    BaseRecyclerAdapter<DependentUserModel, DependentUsersAdapter.DependentUsersViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DependentUsersViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return DependentUsersViewHolder(RowDependentUserBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: DependentUsersViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class DependentUsersViewHolder(private val binding: RowDependentUserBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val dependentUser = getItem(position)
            binding.dependentUser = dependentUser
            binding.executePendingBindings()
            binding.dependentUserAvatar.loadAvatar(dependentUser.avatar)
            binding.root.setVidzyClickListener {
                onClick(dependentUser)
                selectDependentUser(position)
            }
        }
    }

    fun selectDependentUser(position: Int) {
        try {
            allItems.forEach {
                it.selected = false
            }
            allItems[position].selected = true
            notifyDataSetChanged()
        } catch (e: Exception) {
            Logger.e(e)
        }
    }

}
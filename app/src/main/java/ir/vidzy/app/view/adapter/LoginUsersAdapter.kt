package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowLoginUserBinding
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.setVidzyClickListener

class LoginUsersAdapter(
    objects: MutableList<UserUiModel>,
    val onClick: (UserUiModel) -> Unit
) :
    BaseRecyclerAdapter<UserUiModel, LoginUsersAdapter.LoginUsersViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoginUsersViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return LoginUsersViewHolder(RowLoginUserBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: LoginUsersViewHolder, position: Int) {
        holder.bind(position)
    }


    inner class LoginUsersViewHolder(private val binding: RowLoginUserBinding) :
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
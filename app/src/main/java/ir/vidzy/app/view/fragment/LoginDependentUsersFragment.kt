package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.R
import ir.vidzy.app.view.adapter.DependentUsersAdapter
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login_dependent_users.*

class LoginDependentUsersFragment : BaseFragment() {

    override fun fragmentTag(): String = "LoginDependentUsersFragment"

    private lateinit var viewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        return inflater.inflate(R.layout.fragment_login_dependent_users, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    override fun onResume() {
        super.onResume()
        viewModel.username = ""
    }

    private fun initView() {
        initDependentUserList()
    }

    private fun initDependentUserList() {
        dependentUsersList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        dependentUsersList.itemAnimator = null
        val dependentUsersAdapter = viewModel.dependentUsers.value?.let {
            DependentUsersAdapter(it) { dependentUser ->
                viewModel.username = dependentUser.username
                viewModel.selectUserFromList()
                viewModel.loginTheChild(dependentUser)
            }
        }
        dependentUsersList.adapter = dependentUsersAdapter
    }


}
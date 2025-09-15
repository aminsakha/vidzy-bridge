package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentLoginDependentUsersBinding
import ir.kidzyland.story.view.adapter.LoginUsersAdapter
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginDependentUsersFragment : BaseFragment() {

    override fun fragmentTag(): String = "LoginDependentUsersFragment"

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginDependentUsersBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)

        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_login_dependent_users, container, false
        )
        binding.loginViewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initDependentUserList()
    }

    override fun onResume() {
        super.onResume()
        viewModel.setUserData(0)
    }


    private fun initDependentUserList() {
        binding.dependentUsersList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        binding.dependentUsersList.itemAnimator = null
        val loginUsersAdapter = viewModel.dependentUsers.value?.let {
            LoginUsersAdapter(it) { dependentUser ->
                viewModel.isNewUser = false
                viewModel.setUserData(dependentUser.ssoId)
                viewModel.nickname.value = dependentUser.name
                viewModel.selectChildToLogin()
                viewModel.childLogin()
                viewModel.selectFromChildrenEvent()
            }
        }
        binding.dependentUsersList.adapter = loginUsersAdapter

    }
}
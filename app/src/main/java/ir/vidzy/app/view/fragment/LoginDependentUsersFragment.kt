package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.databinding.FragmentLoginDependentUsersBinding
import ir.vidzy.app.view.adapter.LoginUsersAdapter
import ir.vidzy.app.viewmodel.LoginViewModel

class LoginDependentUsersFragment : BaseFragment() {

    override fun fragmentTag(): String = "LoginDependentUsersFragment"

    private lateinit var viewModel: LoginViewModel

    private lateinit var binding: FragmentLoginDependentUsersBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        binding = FragmentLoginDependentUsersBinding.inflate(layoutInflater)
        return binding.root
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
        binding.dependentUsersList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        binding.dependentUsersList.itemAnimator = null
        val loginUsersAdapter =
            viewModel.dependentUsers.value?.let {
                LoginUsersAdapter(it) { dependentUser ->
                    viewModel.onSelectChildClick()
                    viewModel.loginAuthorizedChild(dependentUser.ssoId)
                }
            }
        binding.dependentUsersList.adapter = loginUsersAdapter
    }
}

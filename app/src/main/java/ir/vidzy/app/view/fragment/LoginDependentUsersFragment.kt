package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginDependentUsersBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.message
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.DependentUsersAdapter
import ir.vidzy.app.viewmodel.LoginViewModel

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

        binding.confirmMobileNumberButton.setVidzyClickListener {
            if (viewModel.canCreateNewUser()) {
                viewModel.showEnterUserData()
            } else
                requireActivity().message(message = R.string.max_dependent_user_count)
        }
    }

    private fun initDependentUserList() {
        binding.dependentUsersList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        binding.dependentUsersList.itemAnimator = null
        viewModel.dependentUsers.value?.let {
            if (it.size > 1)
                binding.confirmMobileNumberButton.gone()
            else
                binding.confirmMobileNumberButton.show()
        }
        val dependentUsersAdapter = viewModel.dependentUsers.value?.let {
            DependentUsersAdapter(it) { dependentUser ->
                viewModel.username = dependentUser.username
                viewModel.selectUserFromList()
                viewModel.loginTheChild(dependentUser)
            }
        }
        binding.dependentUsersList.adapter = dependentUsersAdapter
    }


}
package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginDependentUsersBinding
import ir.vidzy.app.view.adapter.DependentUsersAdapter
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login_dependent_users.*
import kotlinx.android.synthetic.main.fragment_login_enter_data.*

class LoginDependentUsersFragment : BaseFragment() {

    override fun fragmentTag(): String = "LoginDependentUsersFragment"

    private lateinit var viewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)

        val binding: FragmentLoginDependentUsersBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_login_dependent_users, container, false
        )
        binding.loginViewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initDependentUserList()
        initView()
    }

    override fun onResume() {
        super.onResume()
        viewModel.username = ""
    }

    private fun initView() {
        btnNewUser.setOnClickListener {
            if(viewModel.canCreateNewUser()) {
                viewModel.isNewUser = true
                viewModel.showEnterUserData()
            }
            else
                showToast(textRes = R.string.max_dependent_user_count)
        }

    }

    private fun initDependentUserList() {
        dependentUsersList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        dependentUsersList.itemAnimator = null
        val dependentUsersAdapter = viewModel.dependentUsers.value?.let {
            DependentUsersAdapter(it) { dependentUser ->
                viewModel.isNewUser = false
                viewModel.username = dependentUser.username
                Logger.d("dependentUser.username : ${dependentUser.username}")
                viewModel.selectUserFromList()
                viewModel.requestForOtp()
            }
        }
        dependentUsersList.adapter = dependentUsersAdapter

        dependentUsersRightArrow.setOnClickListener {
            val linearLayoutManager = (dependentUsersList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < dependentUsersAdapter?.itemCount?.minus(1)!!) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1
                )
            }
        }
        dependentUsersLeftArrow.setOnClickListener {
            val linearLayoutManager = (dependentUsersList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findFirstCompletelyVisibleItemPosition() > 0) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition() - 1
                )
            }
        }
    }


}
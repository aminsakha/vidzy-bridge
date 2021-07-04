package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterPhoneBinding
import ir.vidzy.app.viewmodel.LoginViewModel

class LoginEnterMobileFragment: BaseFragment() {

    override fun fragmentTag(): String = " EnterMobileFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val viewModel =  ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        val binding: FragmentLoginEnterPhoneBinding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_login_enter_phone, container, false
        )

        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }


}
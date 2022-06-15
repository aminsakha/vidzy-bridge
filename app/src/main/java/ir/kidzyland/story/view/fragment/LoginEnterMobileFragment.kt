package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentLoginEnterPhoneBinding
import ir.kidzyland.story.view.utils.extension.hideKeyboard
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginEnterMobileFragment : BaseFragment() {

    override fun fragmentTag(): String = " EnterMobileFragment"

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginEnterPhoneBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_login_enter_phone, container, false
        )

        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initObservers()

    }

    private fun initObservers() {
        viewModel.mobileError.observe(viewLifecycleOwner) { hasError ->
            if (hasError)
                YoYo.with(Techniques.Shake).playOn(binding.edtLoginMobileNum)
        }

        binding.edtLoginMobileNum.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                activity?.hideKeyboard(requireView())
                v.clearFocus()
                binding.parent.requestFocus()
                viewModel.requestForOtpForParent()
            }
            false
        }
    }


}
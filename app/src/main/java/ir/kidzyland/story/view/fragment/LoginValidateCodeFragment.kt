package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentLoginValidateCodeBinding
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hideKeyboard
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginValidateCodeFragment : BaseFragment() {

    override fun fragmentTag(): String = "ValidateCodeFragment"

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginValidateCodeBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_login_validate_code, container, false
        )

        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }

    private fun initViews() {
        binding.otpCodeView.setOtpCompletionListener {
            activity?.hideKeyboard(requireView())
            if (viewModel.childLoginProcess)
                viewModel.verifyOtpForParent()
            else
                viewModel.confirmOtpCode()
        }

        binding.btnSendCodeAgain.setOnClickListener {
            if (viewModel.childLoginProcess)
                viewModel.requestForOtpForParent()
            else
                viewModel.requestForOtp()
        }

        binding.otpCodeView.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                activity?.hideKeyboard(requireView())
                v.clearFocus()
                binding.txtViewEnterCode.requestFocus()
                if (viewModel.childLoginProcess)
                    viewModel.requestForOtpForParent()
                else
                    viewModel.requestForOtp()
            }
            false
        }
    }

    fun initObservers() {
        viewModel.timerUpdated.observe(viewLifecycleOwner) { seconds ->
            if (seconds > 0) {
                binding.optCodeTimer.text =
                    getString(R.string.login_validate_send_code_again_timer, seconds.toString())
                binding.optCodeTimer.show()
                binding.btnSendCodeAgain.gone()
            } else {
                binding.btnSendCodeAgain.show()
                binding.optCodeTimer.gone()
            }
        }

        viewModel.clearOtpView.observe(viewLifecycleOwner) {
            if (it)
                binding.otpCodeView.setText("")
        }

        viewModel.retrivedOtpCode.observe(viewLifecycleOwner) { code ->
            binding.otpCodeView.setText(code)
        }
    }
}
package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginValidateCodeBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login_validate_code.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

open class LoginValidateCodeFragment : BaseFragment() {

    override fun fragmentTag(): String = "ValidateCodeFragment"

    private lateinit var viewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        val binding: FragmentLoginValidateCodeBinding = DataBindingUtil.inflate(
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
        otpCodeView.setOtpCompletionListener {
            activity?.hideKeyboard(requireView())
            viewModel.confirmOtp(requireContext())
        }

        otpCodeView.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                lifecycleScope.launch{
                    delay(1000)
                    otpCodeView.showSoftKey(requireActivity())
                }
        }

        otpCodeView.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                activity?.hideKeyboard(requireView())
                v.clearFocus()
                txtViewEnterCode.requestFocus()
                viewModel.confirmOtp(requireContext())
            }
            false
        }
    }

    fun initObservers() {
        viewModel.timerUpdated.observe(viewLifecycleOwner) { seconds ->
            if (seconds > 0) {
                optCodeTimer.text =
                    getString(R.string.login_validate_send_code_again_timer, seconds.toString())
                optCodeTimer.show()
                btnSendCodeAgain.gone()
            } else {
                btnSendCodeAgain.show()
                optCodeTimer.gone()
            }
        }

        viewModel.clearOtpView.observe(viewLifecycleOwner) {
            if (it)
                otpCodeView.setText("")
        }

        viewModel.retrivedOtpCode.observe(viewLifecycleOwner) { code ->
            otpCodeView.setText(code)
        }
    }
}
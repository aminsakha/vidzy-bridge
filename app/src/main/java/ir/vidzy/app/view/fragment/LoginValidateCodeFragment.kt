package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.*
import android.view.inputmethod.EditorInfo
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginValidateCodeBinding
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

open class LoginValidateCodeFragment : BaseFragment() {

    override fun fragmentTag(): String = "ValidateCodeFragment"

    private lateinit var viewModel: LoginViewModel

    private lateinit var binding: FragmentLoginValidateCodeBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        binding = FragmentLoginValidateCodeBinding.inflate(layoutInflater)

        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    private fun initViews() {

        // otp width and height initialization
        binding.root.post {
            if (!isAdded || !binding.root.isAttachedToWindow) {
                return@post
            }
            val screenWidth = binding.root.width
            val itemWidth =
                (screenWidth -
                        10 * binding.root.resources.getDimensionPixelSize(R.dimen.margin_padding_tiny) -
                        2 *
                        binding.root.resources.getDimensionPixelSize(
                            R.dimen.margin_padding_normal
                        )) / 6

            binding.otpCodeView.itemWidth = itemWidth
            binding.otpCodeView.itemHeight = itemWidth
        }

        binding.confirmButton.setVidzyClickListener {
            activity?.hideKeyboard(binding.root)
            viewModel.confirmParentOtpCode()
        }

        binding.otpCodeView.setOtpCompletionListener {
            activity?.hideKeyboard(binding.root)
            viewModel.confirmParentOtpCode()
        }

        binding.otpCodeView.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                lifecycleScope.launch {
                    delay(1000)
                    val currentActivity = activity ?: return@launch
                    if (!isAdded || view == null || !binding.root.isAttachedToWindow) return@launch
                    binding.otpCodeView.showSoftKey(currentActivity)
                }
        }

        binding.otpCodeView.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                activity?.hideKeyboard(binding.root)
                v.clearFocus()
                binding.txtViewEnterCode.requestFocus()
                viewModel.confirmParentOtpCode()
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
            if (it) binding.otpCodeView.setText("")
        }

        viewModel.retrivedOtpCode.observe(viewLifecycleOwner) { code ->
            binding.otpCodeView.setText(code)
        }
    }
}

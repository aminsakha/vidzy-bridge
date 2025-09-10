package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.databinding.FragmentLoginEnterPhoneBinding
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


open class LoginEnterMobileFragment : BaseFragment() {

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

        binding = FragmentLoginEnterPhoneBinding.inflate(inflater)

        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()

    }

    private fun initViews() {
        if (requireActivity().isLandscapeDevice())
            binding.edtLoginMobileNum.requestFocus()
        binding.edtLoginMobileNum.setOnFocusChangeListener { v, hasFocus ->
            Log.d("setOnFocusChange", "hasFocus : $hasFocus")
            if (hasFocus)
                lifecycleScope.launch {
                    delay(1000)
                    binding.edtLoginMobileNum.showSoftKey(requireActivity())
                }
        }

        binding.confirmMobileNumberButton.setVidzyClickListener {
            viewModel.apply {
                requestForOtpCode(mobileNumber)
            }
        }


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
                viewModel.apply {
                    requestForOtpCode(mobileNumber)
                }
            }
            false
        }
    }


}
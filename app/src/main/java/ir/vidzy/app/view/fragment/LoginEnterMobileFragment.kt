package ir.vidzy.app.view.fragment

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterPhoneBinding
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login_enter_phone.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


open class LoginEnterMobileFragment : BaseFragment() {

    override fun fragmentTag(): String = " EnterMobileFragment"

    private lateinit var viewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        val binding: FragmentLoginEnterPhoneBinding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_login_enter_phone, container, false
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
        edtLoginMobileNum.setOnFocusChangeListener { v, hasFocus ->
            Log.d("setOnFocusChangeListener", "hasFocus : $hasFocus")
            if (hasFocus)
                lifecycleScope.launch {
                    delay(1000)
                    edtLoginMobileNum.showSoftKey(requireActivity())
                }
        }
    }

    private fun initObservers() {
        viewModel.mobileError.observe(viewLifecycleOwner) { hasError ->
            if (hasError)
                YoYo.with(Techniques.Shake).playOn(edtLoginMobileNum)
        }

        edtLoginMobileNum.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                activity?.hideKeyboard(requireView())
                v.clearFocus()
                parent.requestFocus()
                viewModel.apply {
                    requestOtpForParent(mobileNumber)
                }
            }
            false
        }
    }


}
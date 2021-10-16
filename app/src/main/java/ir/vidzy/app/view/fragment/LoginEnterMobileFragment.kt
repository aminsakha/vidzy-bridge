package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterPhoneBinding
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.view.activity.LoginActivity
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.activity_single_video.*
import kotlinx.android.synthetic.main.activity_single_video.root
import kotlinx.android.synthetic.main.activity_single_video_alt.*
import kotlinx.android.synthetic.main.fragment_login_enter_phone.*

class LoginEnterMobileFragment: BaseFragment() {

    override fun fragmentTag(): String = " EnterMobileFragment"

    private lateinit var viewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel =  ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)
        viewModel.clearFields()

        val binding: FragmentLoginEnterPhoneBinding = DataBindingUtil.inflate(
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
                YoYo.with(Techniques.Shake).playOn(edtLoginMobileNum)
        }

        viewModel.usernameError.observe(viewLifecycleOwner) { hasError ->
            if (hasError)
                YoYo.with(Techniques.Shake).playOn(edtUsername)
        }
        edtLoginMobileNum.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                activity?.hideKeyboard(requireView())
                v.clearFocus()
                parent.requestFocus()
            }
            false
        }
    }


}
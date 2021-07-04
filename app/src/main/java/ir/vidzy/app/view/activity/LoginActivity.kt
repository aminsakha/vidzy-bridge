package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.LoginEnterDataFragment
import ir.vidzy.app.view.fragment.LoginEnterMobileFragment
import ir.vidzy.app.view.fragment.LoginValidateCodeFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.activity_login.*

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

    private val viewModel: LoginViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

        initView()
        initObserver()
    }

    private fun initView() {
        btnLoginAction.setVidzyClickListener {
            when {
                viewModel.isEnterPhoneNumState() -> viewModel.showEnterUserData()
                viewModel.isEnterUserDataState() -> viewModel.sendOtpCode()
                else -> viewModel.confirmOtpCode()
            }
        }

        btnLoginClose.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun initObserver() {
        viewModel.currentState.observe(this) { loginState ->
            when(loginState) {
                LoginViewModel.LoginState.ENTER_PHONE_NUM -> showEnterMobileFragment()
                LoginViewModel.LoginState.ENTER_USER_DATA -> showEnterUserDataFragment()
                LoginViewModel.LoginState.VALIDATE_OTP_CODE -> showValidateCodeFragment()
                LoginViewModel.LoginState.SUCCESSFUL_LOGIN -> {
                    Toaster.message(this, R.string.login_successful_page_description)
                    finish()
                }
            }
        }

        viewModel.backPressedDisabled.observe(this) { disabled ->
            if (disabled)
                btnLoginClose.hide()
            else
                btnLoginClose.show()
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }
    }

    /**
     * Fragments
     */

    private fun showEnterMobileFragment(){
        showFragment(LoginEnterMobileFragment())
    }

    private fun showEnterUserDataFragment(){
        showFragment(LoginEnterDataFragment())
    }

    private fun showValidateCodeFragment(){
        showFragment(LoginValidateCodeFragment())
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.loginContentFrame)
    }


    override fun onBackPressed() {
        if (!viewModel.isBackPressedDisabled()) {
            handleBackPressed()
        }
    }

    private fun handleBackPressed() {
        when {
            viewModel.isEnterPhoneNumState() -> {
                if (isTaskRoot) {
                    startActivity(Intent(this, MainActivity::class.java))
                }
                finish()
            } else -> {
                viewModel.backToTheLastState()
            }
        }
    }


}
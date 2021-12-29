package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.fragment.*
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.activity_login.*

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

    private val viewModel: LoginViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)
        viewModel.sendOpenAppLoginModeEvent()
        initView()
        initObserver()
    }

    private fun initView() {
        btnLoginAction.setVidzyClickListener {
            when {
                viewModel.isEnterPhoneNumState() -> viewModel.getDependentUsers()
                viewModel.isEnterUserDataState() -> viewModel.sendOtpCode()
                viewModel.isDependentUsersState() -> {
                    if(viewModel.canCreateNewUser()) {
                        viewModel.isNewUser = true
                        viewModel.showEnterUserData()
                    }
                    else
                        this.message(message = R.string.max_dependent_user_count)
                }
                else -> viewModel.confirmOtpCode()
            }
        }

        btnAbout.setVidzyClickListener{
            viewModel.showAboutUs()
        }

        btnPrivacy.setVidzyClickListener{
            viewModel.showPrivacyPolicy()
        }

        btnLoginClose.setVidzyClickListener {
            finish()
        }

        btnBack.setVidzyClickListener{
            onBackPressed()
        }
    }

    private fun initObserver() {
        viewModel.currentState.observe(this) { loginState ->
            when(loginState) {
                LoginViewModel.LoginState.ENTER_PHONE_NUM -> showEnterMobileFragment()
                LoginViewModel.LoginState.DEPENDENT_USERS_LOGIN -> showDependentUsersLoginFragment()
                LoginViewModel.LoginState.ENTER_USER_DATA -> showEnterUserDataFragment()
                LoginViewModel.LoginState.VALIDATE_OTP_CODE -> showValidateCodeFragment()
                LoginViewModel.LoginState.ABOUT_US -> showAboutFragment()
                LoginViewModel.LoginState.PRIVACY_POLICY -> showPrivacyFragment()
                LoginViewModel.LoginState.SUCCESSFUL_LOGIN -> {
                    Toaster.message(this, R.string.login_successful_page_description)
                    showMainActivity()
                }
            }

            if (viewModel.isEnterPhoneNumState()) {
                btnAbout.show()
                btnPrivacy.show()
            } else {
                btnAbout.hide()
                btnPrivacy.hide()
            }

            if (viewModel.isAboutUsState() || viewModel.isPrivacyState())  {
                btnLoginAction.hide()
            } else {
                btnLoginAction.show()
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
        btnLoginAction.text = getString(R.string.login_confirm_button)
        showFragment(LoginEnterMobileFragment())
    }

    private fun showDependentUsersLoginFragment() {
        btnLoginAction.text = getString(R.string.login_im_new_user)
        showFragment(LoginDependentUsersFragment())
    }

    private fun showEnterUserDataFragment(){
        btnLoginAction.text = getString(R.string.login_confirm_button)
        showFragment(LoginEnterDataFragment())
    }

    private fun showValidateCodeFragment(){
        btnLoginAction.text = getString(R.string.login_confirm_button)
        showFragment(LoginValidateCodeFragment())
    }

    private fun showAboutFragment(){
        showFragment(LoginAboutFragment())
    }

    private fun showPrivacyFragment(){
        showFragment(LoginPrivacyFragment())
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.loginContentFrame, false)
    }


    override fun onBackPressed() {
        if (!viewModel.isBackPressedDisabled()) {
            handleBackPressed()
        }
    }

    private fun handleBackPressed() {
        when {
            viewModel.isEnterPhoneNumState() -> {
                showMainActivity()
            } else -> {
                viewModel.backToTheLastState()
            }
        }
    }

}
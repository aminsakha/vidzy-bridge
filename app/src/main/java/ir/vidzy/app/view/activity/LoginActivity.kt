package ir.vidzy.app.view.activity

import android.content.*
import android.os.Build
import android.os.Bundle
import androidx.activity.viewModels
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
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
                    if (viewModel.canCreateNewUser()) {
                        viewModel.isNewUser = true
                        viewModel.showEnterUserData()
                    } else
                        this.message(message = R.string.max_dependent_user_count)
                }
                else -> viewModel.confirmOtpCode()
            }
        }

        btnAbout.setVidzyClickListener {
            viewModel.showAboutUs()
        }

        btnPrivacy.setVidzyClickListener {
            viewModel.showPrivacyPolicy()
        }

        btnLoginClose.setVidzyClickListener {
            finish()
        }

        btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun initObserver() {
        viewModel.currentState.observe(this) { loginState ->
            when (loginState) {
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

            if (viewModel.isAboutUsState() || viewModel.isPrivacyState()) {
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

        viewModel.startListeningForOtp.observe(this) { startListeneing ->
            if (startListeneing)
                listenForOtpCode()
        }
    }

    /**
     * Read Otp code from sms
     * Start listening for SMS User Consent broadcasts from senderPhoneNumber
     */
    private fun listenForOtpCode() {
        registerSMSRetrieverBroadCast()
        val task = SmsRetriever.getClient(this).startSmsUserConsent(null)
        task.addOnCompleteListener {
            Logger.d("Listening for otp ... ")
        }
    }

    private fun registerSMSRetrieverBroadCast() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
            registerReceiver(smsVerificationReceiver, intentFilter)
        }
    }

    private val SMS_CONSENT_REQUEST = 2892  // Set to an unused request code
    private val smsVerificationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (SmsRetriever.SMS_RETRIEVED_ACTION == intent.action) {
                val extras = intent.extras
                val smsRetrieverStatus = extras?.get(SmsRetriever.EXTRA_STATUS) as Status

                when (smsRetrieverStatus.statusCode) {
                    CommonStatusCodes.SUCCESS -> {
                        // Get consent intent
                        val consentIntent =
                            extras.getParcelable<Intent>(SmsRetriever.EXTRA_CONSENT_INTENT)
                        try {
                            // Start activity to show consent dialog to user, activity must be started in
                            // 5 minutes, otherwise you'll receive another TIMEOUT intent
                            startActivityForResult(consentIntent, SMS_CONSENT_REQUEST)
                        } catch (e: ActivityNotFoundException) {
                            // Handle the exception ...
                        }
                    }
                    CommonStatusCodes.TIMEOUT -> {
                        // Time out occurred, handle the error.
                    }
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SMS_CONSENT_REQUEST && resultCode == RESULT_OK) {
            // Get SMS message content
            val message = data?.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)
            // Extract one-time code from the message and complete verification
            // `sms` contains the entire text of the SMS message, so you will need
            message?.let {
                 val otpCodeString = it.substring(it.lastIndex-5, it.length)
                val otpCode = otpCodeString.toIntOrNull()
                otpCode?.let { code -> viewModel.setRetivedOtpCode(code.toString()) }
            }
        }
    }

    /**
     * Fragments
     */

    private fun showEnterMobileFragment() {
        btnLoginAction.text = getString(R.string.login_confirm_button)
        showFragment(LoginEnterMobileFragment())
    }

    private fun showDependentUsersLoginFragment() {
        btnLoginAction.text = getString(R.string.login_im_new_user)
        showFragment(LoginDependentUsersFragment())
    }

    private fun showEnterUserDataFragment() {
        btnLoginAction.text = getString(R.string.login_confirm_button)
        showFragment(LoginEnterDataFragment())
    }

    private fun showValidateCodeFragment() {
        btnLoginAction.text = getString(R.string.login_confirm_button)
        showFragment(LoginValidateCodeFragment())
    }

    private fun showAboutFragment() {
        showFragment(LoginAboutFragment())
    }

    private fun showPrivacyFragment() {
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

    override fun onDestroy() {
        super.onDestroy()

        // Don't know if the broadcast receiver is registered yet. So, try-catch
        try {
            unregisterReceiver(smsVerificationReceiver) // making SMS User Consent API disable
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun handleBackPressed() {
        when {
            viewModel.isEnterPhoneNumState() -> {
                showMainActivity()
            }
            else -> {
                viewModel.backToTheLastState()
            }
        }
    }

}
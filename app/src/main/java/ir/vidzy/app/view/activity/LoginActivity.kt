package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.helper.SMSReceiver
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.*
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_login.*


@AndroidEntryPoint
class LoginActivity : BaseActivity(), SMSReceiver.OTPReceiveListener {

    private val viewModel: LoginViewModel by viewModels()
    private var smsReceiver: SMSReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)
        viewModel.sendOpenAppLoginModeEvent()
        initView()
        initObserver()

        // just need to be called once!
//        val appSign = AppSignatureHashHelper(this)
//        Logger.e("App hash is : ${appSign.appSignatures[0]}")
    }

    override fun onResume() {
        super.onResume()

        viewModel.checkForUpdate()
    }

    private fun initView() {

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        btnLoginAction.setTvFocusableChange()
        btnLoginAction.setVidzyClickListener {
            when {
                viewModel.isEnterPhoneNumState() -> viewModel.apply {
                    requestForOtpCode(mobileNumber)
                }

                viewModel.isEnterUserDataState() -> viewModel.registerNewChild(this)
                viewModel.isDependentUsersState() -> {
                    if (viewModel.canCreateNewUser()) {
                        viewModel.showEnterUserData()
                    } else
                        this.message(message = R.string.max_dependent_user_count)
                }

                else -> {
                    viewModel.confirmOtp(this)
                }
            }
        }

        btnAbout.setTvFocusableChange()
        btnAbout.setVidzyClickListener {
            viewModel.showAboutUs()
        }

        btnPrivacy.setTvFocusableChange()
        btnPrivacy.setVidzyClickListener {
            viewModel.showPrivacyPolicy()
        }

        btnLoginClose.setTvFocusableChange()
        btnLoginClose.setVidzyClickListener {
            finish()
        }

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    private fun initObserver() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
/*            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }*/
        }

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
                    finishLoginActivity(Activity.RESULT_CANCELED)
                }
            }

            if (viewModel.isEnterPhoneNumState()) {
                btnAbout.show()
                btnPrivacy.show()
                btnLoginAction.show()
            } else {
                btnAbout.hide()
                btnPrivacy.hide()
            }

            if (viewModel.isAboutUsState() || viewModel.isPrivacyState()) {
                btnLoginAction.hide()
            } else {
                btnLoginAction.show()
            }

            if (viewModel.isDependentUsersState() && !viewModel.canCreateNewUser()) {
                btnLoginAction.hide()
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

        // show update app dialog
        viewModel.updateReady.observe(this) { updateModel ->
            DialogManager.showUpdateAppDialog(
                this,
                updateModel.title,
                updateModel.description,
                updateModel.newFeatures,
                onPositive = {
                    viewModel.sendClickOnYesUpdateDialog()
                    openAppPageInMarket(
                        directLink = updateModel.link,
                        podBoxLink = updateModel.podBoxLink
                    )
                },
                onDismiss = {
                    viewModel.sendClickOnNoUpdateDialog()
                    if (updateModel.isForceUpdate)
                        finish()
                }
            )
        }

        viewModel.dataCleared.observe(this) { restart ->
            if (restart)
                resetApp()
        }

    }

    /**
     * Read Otp code from sms
     * Start listening for SMS User Consent broadcasts from senderPhoneNumber
     */
    private fun listenForOtpCode() {
        try {
            smsReceiver = SMSReceiver()
            smsReceiver?.setOTPListener(this)
            val intentFilter = IntentFilter()
            intentFilter.addAction(SmsRetriever.SMS_RETRIEVED_ACTION)
            this.registerReceiver(smsReceiver, intentFilter)
            val client = SmsRetriever.getClient(this)
            val task: Task<Void> = client.startSmsRetriever()
            task.addOnSuccessListener(OnSuccessListener<Void?> {
                Logger.d("SmsRetriever start successfully")
            })
            task.addOnFailureListener(OnFailureListener {
                Logger.d("SmsRetriever start has error, ${it.stackTrace}")
            })
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    override fun onOTPReceived(otp: String?) {
        Logger.d("otp received, $otp")

        otp?.let {
            val otpCodeString = extractSixDigitNumber(it)
            val otpCode = otpCodeString?.toIntOrNull()
            Logger.d("otpTest", "otpCode is :  $otpCode")
            otpCode?.let { code -> viewModel.setRetrivedOtpCode(code.toString()) }
        }

        smsReceiver?.let {
            unregisterReceiver(it)
            smsReceiver = null
        }
    }

    override fun onOTPTimeOut() {
        Logger.d("Otp retirver timeout")
    }

    override fun onOTPReceivedError(error: String?) {
        Logger.d("Otp retirver has an error, $error")
    }

    /**
     * Fragments
     */

    private fun showEnterMobileFragment() {
        btnLoginAction.text = getString(R.string.login_confirm_button)
        btnBack.gone()
        showFragment(LoginEnterMobileFragment())
    }

    private fun showDependentUsersLoginFragment() {
        btnLoginAction.text = getString(R.string.login_in_new_user)
        btnBack.show()
        showFragment(LoginDependentUsersFragment())
    }

    private fun showEnterUserDataFragment() {
        btnLoginAction.text = getString(R.string.login_confirm_button)
        btnBack.show()
        showFragment(LoginEnterDataFragment())
    }

    private fun showValidateCodeFragment() {
        btnLoginAction.text = getString(R.string.login_confirm_button)
        btnBack.show()
        showFragment(LoginValidateCodeFragment())
    }

    private fun showAboutFragment() {
        btnBack.show()
        showFragment(LoginAboutFragment())
    }

    private fun showPrivacyFragment() {
        btnBack.show()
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
        smsReceiver?.let { unregisterReceiver(it) }
    }

    private fun handleBackPressed() {
        when {
            viewModel.isEnterPhoneNumState() -> {
                showMainActivity()
            }

            else -> {
                viewModel.calculatePreviousState()
            }
        }
    }

    fun extractSixDigitNumber(input: String): String? {
        val regex = Regex("\\d{6}")
        val matchResult = regex.find(input)
        return matchResult?.value
    }

}
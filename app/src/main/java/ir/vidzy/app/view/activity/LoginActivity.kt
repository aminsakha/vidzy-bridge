package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.viewModels
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityLoginBinding
import ir.vidzy.app.helper.SMSReceiver
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.openAppPageInMarket
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.LoginAboutFragment
import ir.vidzy.app.view.fragment.LoginDependentUsersFragment
import ir.vidzy.app.view.fragment.LoginEnterDataFragment
import ir.vidzy.app.view.fragment.LoginEnterMobileFragment
import ir.vidzy.app.view.fragment.LoginPrivacyFragment
import ir.vidzy.app.view.fragment.LoginValidateCodeFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.LoginViewModel


@AndroidEntryPoint
class LoginActivity : BaseActivity(), SMSReceiver.OTPReceiveListener {

    private val viewModel: LoginViewModel by viewModels()
    private var smsReceiver: SMSReceiver? = null

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initObserver()


    }

    override fun onResume() {
        super.onResume()

        viewModel.checkForUpdate()
    }

    private fun initView() {

        viewModel.sendOpenAppLoginModeEvent()

        binding.toolBar.titleTextView.text =
            resources.getText(R.string.layout_login_register_or_login)

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        /*        binding.btnLoginAction.setTvFocusableChange()
                binding.btnLoginAction.setVidzyClickListener {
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
                }*/


        binding.btnAbout.setTvFocusableChange()
        binding.btnAbout.setVidzyClickListener {
            viewModel.showAboutUs()
        }

        binding.btnPrivacy.setTvFocusableChange()
        binding.btnPrivacy.setVidzyClickListener {
            viewModel.showPrivacyPolicy()
        }

        /*        binding.btnLoginClose.setTvFocusableChange()
                binding.btnLoginClose.setVidzyClickListener {
                    finish()
                }*/

        binding.toolBar.backButton.setTvFocusableChange()
        binding.toolBar.backButton.setVidzyClickListener {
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

            /*            if (viewModel.isEnterPhoneNumState()) {
                            binding.btnAbout.show()
                            binding.btnPrivacy.show()
                            binding.btnLoginAction.show()
                        } else {
                            binding.btnAbout.hide()
                            binding.btnPrivacy.hide()
                        }*/

            if (viewModel.isAboutUsState() || viewModel.isPrivacyState()) {
//                binding.btnLoginAction.hide()
            } else {
//                binding.btnLoginAction.show()
            }

            if (viewModel.isDependentUsersState() && !viewModel.canCreateNewUser()) {
//                binding.btnLoginAction.hide()
            }

        }

        viewModel.backPressedDisabled.observe(this) { disabled ->
/*            if (disabled)
                binding.btnLoginClose.hide()
            else
                binding.btnLoginClose.show()*/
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
        showSmallFragment(LoginEnterMobileFragment())
    }

    private fun showDependentUsersLoginFragment() {

        showSmallFragment(LoginDependentUsersFragment())
    }

    private fun showEnterUserDataFragment() {
        showLargeFragment(LoginEnterDataFragment())
    }

    private fun showValidateCodeFragment() {

        showSmallFragment(LoginValidateCodeFragment())
    }

    private fun showAboutFragment() {
        VidzyInformationActivity.showAboutUsActivity(this)
    }

    private fun showPrivacyFragment() {
        VidzyInformationActivity.showPrivacyActivity(this)
    }

    private fun showSmallFragment(fragment: BaseFragment) {
        binding.loginContentFrameParent.show()
        binding.enterUserDataContentFrameParent.gone()
        binding.btnAbout.show()
        binding.btnPrivacy.show()
        showFragment(fragment, R.id.loginContentFrame, false)
    }

    private fun showLargeFragment(fragment: BaseFragment) {
        binding.loginContentFrameParent.gone()
        binding.enterUserDataContentFrameParent.show()
        binding.btnAbout.gone()
        binding.btnPrivacy.gone()
        showFragment(fragment, R.id.enterUserDataContentFrame, false)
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
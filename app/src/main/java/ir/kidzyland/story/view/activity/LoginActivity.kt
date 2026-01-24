package ir.kidzyland.story.view.activity

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityLoginBinding
import ir.kidzyland.story.helper.SMSReceiver
import ir.kidzyland.story.view.fragment.BaseFragment
import ir.kidzyland.story.view.fragment.LoginAboutFragment
import ir.kidzyland.story.view.fragment.LoginDependentUsersFragment
import ir.kidzyland.story.view.fragment.LoginEnterMobileFragment
import ir.kidzyland.story.view.fragment.LoginPrivacyFragment
import ir.kidzyland.story.view.fragment.LoginValidateCodeFragment
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.extension.fade
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.showFragment
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.LoginViewModel

@AndroidEntryPoint
class LoginActivity : BaseActivity(), SMSReceiver.OTPReceiveListener {

    override fun activityName(): String = "LoginActivity"

    private var smsReceiver: SMSReceiver? = null
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var binding: ActivityLoginBinding

    companion object {

        fun showActivity(context: Context?) {
            context?.let {
                val intent = Intent(context, LoginActivity::class.java)
                it.startActivity(intent)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initObserver()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )
    }


    private fun initView() {
        binding.apply {
            btnLoginActionParent.setStoryClickListener {
                when {
                    viewModel.isEnterPhoneNumState() -> {
                        viewModel.requestOtpForParent()
                    }

                    else -> {
                        viewModel.verifyOtpForParent()
                    }
                }
            }

            btnAbout.setStoryClickListener {
                viewModel.showAboutUs()
            }

            btnPrivacy.setStoryClickListener {
                viewModel.showPrivacyPolicy()
            }

            btnBack.setStoryClickListener {
                onBackPressed()
            }

            binding.loginReason.btnLoginReason.setStoryClickListener {
                viewModel.sendLoginReasonRegisterClickedEvent()

                binding.loginReason.loginInfoParent.gone()
                viewModel.showEnterPhoneNum()
            }
        }
    }

    private fun initObserver() {
        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgLogin.setImageResource(R.drawable.bg_login_night)
                binding.loginReason.bgLoginReason.setImageResource(R.drawable.bg_login_reason_night)
            } else {
                binding.bgLogin.setImageResource(R.drawable.bg_login_day)
                binding.loginReason.bgLoginReason.setImageResource(R.drawable.bg_login_reason_day)
            }
        }

        viewModel.currentState.observe(this) { loginState ->
            loginState?.let {
                when (loginState) {
                    LoginViewModel.LoginState.SHOW_LOGIN_INFO -> showLoginInfo()
                    LoginViewModel.LoginState.ENTER_PHONE_NUM -> showEnterMobileFragment()
                    LoginViewModel.LoginState.DEPENDENT_USERS_LOGIN -> showDependentUsersLoginFragment()
                    LoginViewModel.LoginState.VALIDATE_OTP_CODE -> showValidateCodeFragment()
                    LoginViewModel.LoginState.ABOUT_US -> showAboutFragment()
                    LoginViewModel.LoginState.PRIVACY_POLICY -> showPrivacyFragment()
                    LoginViewModel.LoginState.SUCCESSFUL_LOGIN -> {
                        Toaster.message(this, R.string.login_successful_page_description)
                        showHomeActivity()
                    }
                }
            }

            if (viewModel.isEnterPhoneNumState()) {
                binding.btnAbout.show()
                binding.btnPrivacy.show()
            } else {
                binding.btnAbout.hide()
                binding.btnPrivacy.hide()
            }


            changeBottomConstraint(binding.btnLoginActionParent, R.id.loginContentFrameParent)


            if (viewModel.isAboutUsState() || viewModel.isPrivacyState()) {
                binding.btnLoginActionParent.hide()
            } else {
                binding.btnLoginActionParent.show()
            }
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
            if (startListeneing) {
                listenForOtpCode()
            }
        }

    }

    private fun changeBottomConstraint(view: View, targetViewId: Int) {
        val layoutParams = view.layoutParams as ConstraintLayout.LayoutParams
        layoutParams.bottomToBottom = targetViewId
        view.layoutParams = layoutParams
    }

    /**
     * Read Otp code from sms
     * Start listening for SMS User Consent broadcasts from senderPhoneNumber
     */
    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun listenForOtpCode() {
        try {
            smsReceiver = SMSReceiver()
            smsReceiver?.setOTPListener(this)
            val intentFilter = IntentFilter()
            intentFilter.addAction(SmsRetriever.SMS_RETRIEVED_ACTION)

            // Fix for Android 14+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                registerReceiver(
                    smsReceiver,
                    intentFilter,
                    RECEIVER_EXPORTED
                )
            } else {
                registerReceiver(smsReceiver, intentFilter)
            }

            val client = SmsRetriever.getClient(this)
            val task: Task<Void> = client.startSmsRetriever()
            task.addOnSuccessListener(
                OnSuccessListener<Void?> {
                    AppLog.d("SmsRetriever start successfully")
                }
            )
            task.addOnFailureListener(
                OnFailureListener {
                    AppLog.d("SmsRetriever start has error, ${it.stackTrace}")
                }
            )
        } catch (e: java.lang.Exception) {
            AppLog.d("SmsRetriever start has error, ${e.stackTrace}")
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }

    override fun onOTPReceived(otp: String?) {
        AppLog.d("otp received, $otp")

        otp?.let {
            extractSixDigitNumber(it)?.let { code ->
                viewModel.setRetrievedOtpCode(code)
            }
        }

        smsReceiver?.let {
            unregisterReceiver(it)
            smsReceiver = null
        }
    }

    override fun onOTPTimeOut() {
        AppLog.d("Otp retirver timeout")
    }

    override fun onOTPReceivedError(error: String?) {
        AppLog.d("Otp retirver has an error, $error")
    }

    private fun extractSixDigitNumber(input: String): String? {
        val regex = Regex("\\d{6}")
        val matchResult = regex.find(input)
        return matchResult?.value
    }

    /**
     * Fragments
     */

    private fun showLoginInfo() {
        binding.apply {
            loginReason.loginInfoParent.show()
            viewModel.sendLoginReasonOpenEvent()
        }
    }

    private fun showEnterMobileFragment() {
        binding.title.fade()
        binding.btnLoginActionParent.text = getString(R.string.login_lets_go_next_step)
        showFragment(LoginEnterMobileFragment())
    }

    private fun showDependentUsersLoginFragment() {
        binding.title.fade()
        binding.btnLoginActionParent.text = getString(R.string.login_im_new_user)
        showFragment(LoginDependentUsersFragment())
    }

    private fun showValidateCodeFragment() {
        binding.title.fade()
        binding.btnLoginActionParent.text = getString(R.string.login_confirm_button)
        showFragment(LoginValidateCodeFragment())
    }

    private fun showAboutFragment() {
        binding.title.unFade()
        binding.title.text = getString(R.string.login_about_page)
        showFragment(LoginAboutFragment())
    }

    private fun showPrivacyFragment() {
        binding.title.unFade()
        binding.title.text = getString(R.string.login_privacy)
        showFragment(LoginPrivacyFragment())
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.loginContentFrame, false)
    }

    override fun onDestroy() {
        super.onDestroy()

        // Don't know if the broadcast receiver is registered yet. So, try-catch
        smsReceiver?.let { unregisterReceiver(it) }
    }

    private fun handleBackPressed() {
        if (!viewModel.isBackPressedDisabled()) {
            when {
                viewModel.isLoginInfoState() -> {
                    viewModel.sendLoginReasonDismissedEvent()
                    showHomeActivity()
                }

                else -> {
                    viewModel.backToTheLastState()
                }
            }
        }
    }
}

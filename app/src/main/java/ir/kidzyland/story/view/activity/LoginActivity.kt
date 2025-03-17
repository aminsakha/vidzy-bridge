package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityLoginBinding
import ir.kidzyland.story.databinding.ActivityLoginReasonBinding
import ir.kidzyland.story.helper.AppSignatureHashHelper
import ir.kidzyland.story.helper.SMSReceiver
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.fragment.BaseFragment
import ir.kidzyland.story.view.fragment.LoginAboutFragment
import ir.kidzyland.story.view.fragment.LoginDependentUsersFragment
import ir.kidzyland.story.view.fragment.LoginEnterDataFragment
import ir.kidzyland.story.view.fragment.LoginEnterMobileFragment
import ir.kidzyland.story.view.fragment.LoginPrivacyFragment
import ir.kidzyland.story.view.fragment.LoginValidateCodeFragment
import ir.kidzyland.story.view.utils.extension.fade
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.message
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.showFragment
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class LoginActivity : BaseActivity(), SMSReceiver.OTPReceiveListener {

    override fun activityName(): String = "LoginActivity"

    private var smsReceiver: SMSReceiver? = null
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var binding: ActivityLoginBinding
    private lateinit var loginReasonBinding: ActivityLoginReasonBinding
    private var hideFreePlayButton: Boolean = false

    companion object {
        private const val EXTRA_STORY = "story_extra"
        private const val EXTRA_STORY_ID = "story_extra_id"
        private const val EXTRA_HIDE_FREE_PLAY_BUTTON = "show_free_play_button"

        fun openActivityWithStoryInfo(context: Context?, story: StoryModel) {
            context?.let {
                val intent = Intent(context, LoginActivity::class.java)
                intent.putExtra(EXTRA_STORY, story)
                it.startActivity(intent)
            }
        }

        fun openActivityForCampaign(context: Context?, hideFreePlayButton: Boolean = false) {
            context?.let {
                val intent = Intent(context, LoginActivity::class.java)
                intent.putExtra(EXTRA_HIDE_FREE_PLAY_BUTTON, hideFreePlayButton)
                it.startActivity(intent)
            }
        }

        fun openActivityWithStoryInfo(context: Context?, entityId: Long) {
            context?.let {
                val intent = Intent(context, LoginActivity::class.java)
                intent.putExtra(EXTRA_STORY_ID, entityId)
                it.startActivity(intent)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        loginReasonBinding = binding.loginReason

        setContentView(binding.root)
        handleIntentData()
        // viewModel.sendOpenAppLoginModeEvent()
        initView()
        initObserver()
        saveAdvertisingId()

        // just need to be called once!
        val appSign = AppSignatureHashHelper(this)
        Logger.e("App hash is : ${appSign.appSignatures[0]}")

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )
    }

    private fun saveAdvertisingId() {
        lifecycleScope.launch(Dispatchers.Main) {
            val advertisingId = getAdvertisingId()
            advertisingId?.let {
                viewModel.setAdvertisingId(advertisingId)
                viewModel.askForGuestCredit(viewModel.advertingId!!)
            } ?: run {
                println("Failed to retrieve Advertising ID")
            }
        }
    }


    private suspend fun getAdvertisingId(): String? = withContext(Dispatchers.IO) {
        try {
            val adInfo = AdvertisingIdClient.getAdvertisingIdInfo(applicationContext)
            adInfo.id
        } catch (e: kotlin.Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun initView() {
        binding.apply {
            btnLoginAction.setStoryClickListener {
                when {
                    viewModel.isEnterPhoneNumState() -> {
                        viewModel.requestOtpForParent()
                    }

                    viewModel.isEnterUserDataState() -> {
                        viewModel.createNewChild()
                    }

                    viewModel.isDependentUsersState() -> {
                        if (viewModel.canCreateNewUser()) {
                            viewModel.isNewUser = true
                            viewModel.showEnterUserData()
                        } else {
                            this@LoginActivity.message(message = R.string.max_dependent_user_count)
                        }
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
                viewModel.sendLoginReasonRegisterClickedEvent(
                    viewModel.guestPlayRemainCount,
                    getGustStoryId(),
                    getGustStoryTitle()
                )

                binding.loginReason.loginInfoParent.gone()
                viewModel.showEnterPhoneNum()
            }

            if (hideFreePlayButton){
                binding.loginReason.btnGustPlayParent.gone()

            }else{
                binding.loginReason.btnGustPlayParent.setStoryClickListener {
                    if (viewModel.canPlay) {
                        if (viewModel.storyModel != null) {
                            SingleStoryActivity.playStory(
                                this@LoginActivity,
                                viewModel.storyModel!!,
                                true
                            )
                            sendPlayEvent()
                        } else if (viewModel.storyId != null) {
                            SingleStoryActivity.playStory(
                                this@LoginActivity,
                                viewModel.storyId!!,
                                true
                            )
                            sendPlayEvent()
                        }
                        finish()
                    } else {
                        viewModel.sendGuestWantToPlayMoreFreeStoryEvent()
                        this@LoginActivity.message(message = R.string.error_not_login_more_story_as_guest)
                    }
                }
            }
        }
    }

    private fun sendPlayEvent() {
        viewModel.sendPlayStoryByStationEvent(
            getGustStoryTitle(),
            EventManager.StoryStationType.FROM_LOGIN_ACTIVITY_AS_GUEST
        )
    }

    private fun handleIntentData() {
        // get story data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_STORY)) {
                viewModel.storyModel = getParcelable(EXTRA_STORY)!!
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.storyId = getLong(EXTRA_STORY_ID)
            }

            if (containsKey(EXTRA_HIDE_FREE_PLAY_BUTTON)){
                hideFreePlayButton = getBoolean(EXTRA_HIDE_FREE_PLAY_BUTTON)
            }
        }
    }

    private fun initObserver() {
        nightModeViewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgLogin.setImageResource(R.drawable.bg_login_night)
                loginReasonBinding.bgLoginReason.setImageResource(R.drawable.bg_login_reason_night)
            } else {
                binding.bgLogin.setImageResource(R.drawable.bg_login_day)
                loginReasonBinding.bgLoginReason.setImageResource(R.drawable.bg_login_reason_day)
            }
        }

        viewModel.currentState.observe(this) { loginState ->
            loginState?.let {
                when (loginState) {
                    LoginViewModel.LoginState.SHOW_LOGIN_INFO -> showLoginInfo()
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
            }

            if (viewModel.isEnterPhoneNumState()) {
                binding.btnAbout.show()
                binding.btnPrivacy.show()
            } else {
                binding.btnAbout.hide()
                binding.btnPrivacy.hide()
            }

            if (viewModel.isEnterUserDataState()) {
                changeBottomConstraint(binding.btnLoginActionParent, R.id.parent)
            } else {
                changeBottomConstraint(binding.btnLoginActionParent, R.id.loginContentFrameParent)
            }

            if (viewModel.isAboutUsState() || viewModel.isPrivacyState()) {
                binding.btnLoginActionParent.hide()
            } else {
                binding.btnLoginActionParent.show()
            }
        }

        viewModel.freePlayRemainingCount.observe(this) { freePlayRemainingCount ->
            val text = getString(
                R.string.login_guest_play_remain_count,
                freePlayRemainingCount.toString()
            )
            binding.loginReason.gustPlayStoryRemainCount.text = text

            viewModel.guestPlayRemainCount = freePlayRemainingCount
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

        viewModel.reasonText.observe(this) { loginReasonText ->
            if (!TextUtils.isEmpty(loginReasonText)) {
                binding.loginReason.reasonText.text = loginReasonText.htmlToString()
            } else {
                binding.loginReason.reasonText.text = getString(R.string.login_reason_text)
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
    private fun listenForOtpCode() {
        try {
            smsReceiver = SMSReceiver()
            smsReceiver?.setOTPListener(this)
            val intentFilter = IntentFilter()
            intentFilter.addAction(SmsRetriever.SMS_RETRIEVED_ACTION)
            this.registerReceiver(smsReceiver, intentFilter)
            val client = SmsRetriever.getClient(this)
            val task: Task<Void> = client.startSmsRetriever()
            task.addOnSuccessListener(
                OnSuccessListener<Void?> {
                    Logger.d("SmsRetriever start successfully")
                }
            )
            task.addOnFailureListener(
                OnFailureListener {
                    Logger.d("SmsRetriever start has error, ${it.stackTrace}")
                }
            )
        } catch (e: java.lang.Exception) {
            Logger.d("SmsRetriever start has error, ${e.stackTrace}")
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.sendScreenViewEvent(activityName())
    }

    override fun onOTPReceived(otp: String?) {
        Logger.d("otp received, $otp")

        otp?.let {
            val otpCodeString = extractSixDigitNumber(it)
            val otpCode = otpCodeString?.toIntOrNull()
            otpCode?.let { code -> viewModel.setRetrievedOtpCode(code.toString()) }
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

        if (viewModel.advertingId.isNullOrEmpty()) {
            saveAdvertisingId()

        } else {
            Logger.d("ADVERTISING", viewModel.advertingId!!)
            viewModel.askForGuestCredit(viewModel.advertingId!!)
        }
    }

    private fun showEnterMobileFragment() {
        binding.title.fade()
        binding.btnLoginTextView.text = getString(R.string.login_lets_go_next_step)
        showFragment(LoginEnterMobileFragment())
    }

    private fun showDependentUsersLoginFragment() {
        binding.title.fade()
        binding.btnLoginTextView.text = getString(R.string.login_im_new_user)
        showFragment(LoginDependentUsersFragment())
    }

    private fun showEnterUserDataFragment() {
        binding.title.fade()
        binding.btnLoginTextView.text = getString(R.string.login_lets_go_next_step)
        showFragment(LoginEnterDataFragment())
    }

    private fun showValidateCodeFragment() {
        binding.title.fade()
        binding.btnLoginTextView.text = getString(R.string.login_confirm_button)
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
                    // one of these events will be sent

                    viewModel.sendLoginReasonDismissedEvent(
                        viewModel.guestPlayRemainCount,
                        getGustStoryId(),
                        getGustStoryTitle()
                    )
                    showMainActivity()
                }

                else -> {
                    viewModel.backToTheLastState()
                }
            }
        }
    }

    private fun getGustStoryId(): Long {
        return if (viewModel.storyId != null) {
            viewModel.storyId!!
        } else if (viewModel.storyModel != null) {
            viewModel.storyModel!!.entityId
        } else {
            0
        }
    }

    private fun getGustStoryTitle(): String {
        return if (viewModel.storyModel != null) {
            viewModel.storyModel!!.persianName ?: ""
        } else {
            ""
        }
    }
}

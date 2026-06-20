package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.common.loginNavigationTransitionSpec
import ir.vidzy.app.feature.login.otp.receiver.OtpRetrieverDelegate
import ir.vidzy.app.feature.login.otp.ui.OtpContract
import ir.vidzy.app.feature.login.otp.ui.OtpScreenRoot
import ir.vidzy.app.feature.login.otp.ui.OtpViewModel
import ir.vidzy.app.feature.login.phonenumber.ui.LoginDestination
import ir.vidzy.app.feature.login.phonenumber.ui.PhoneNumberScreenRoot
import ir.vidzy.app.feature.login.phonenumber.ui.PhoneNumberViewModel
import ir.vidzy.app.feature.login.selectchild.ui.SelectChildScreenRoot
import ir.vidzy.app.feature.login.selectchild.ui.SelectChildViewModel
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

    private val phoneNumberViewModel: PhoneNumberViewModel by viewModels()
    private val otpViewModel: OtpViewModel by viewModels()
    private val selectChildViewModel: SelectChildViewModel by viewModels()

    private var destination: LoginDestination by mutableStateOf(LoginDestination.PhoneNumber)
    private val otpRetriever: OtpRetrieverDelegate by lazy {
        OtpRetrieverDelegate(
            context = this,
            onOtpReceived = { otpCode ->
                otpViewModel.onAction(OtpContract.Action.OtpCodeChanged(otpCode))
            },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupBackHandler()
        initObservers()

        setContent {
            ProvideVidzyTheme {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .systemBarsPadding()
                            .background(VidzyTheme.colors.surfaceBackground)
                ) {
                    AnimatedContent(
                        targetState = destination,
                        transitionSpec = loginNavigationTransitionSpec(),
                    ) { currentDestination ->
                        when (currentDestination) {
                            LoginDestination.PhoneNumber ->
                                PhoneNumberScreenRoot(
                                    viewModel = phoneNumberViewModel,
                                    onNavigateToOtp = { phoneNumber ->
                                        destination = LoginDestination.Otp(phoneNumber)
                                    },
                                    onNavigateBack = { showMainActivity() },
                                )

                            is LoginDestination.Otp -> {
                                OtpScreenRoot(
                                    viewModel = otpViewModel,
                                    phoneNumber = currentDestination.phoneNumber,
                                    onNavigateBack = { destination = LoginDestination.PhoneNumber },
                                    onNavigateToPhoneNumber = {
                                        destination = LoginDestination.PhoneNumber
                                    },
                                    onNavigateToSelectChild = { authorizedChildren ->
                                        destination =
                                            LoginDestination.SelectChild(authorizedChildren)
                                    },
                                    onFinishLogin = {
                                        Toaster.message(
                                            this@LoginActivity,
                                            R.string.login_successful_page_description,
                                        )
                                        finishLoginActivity(RESULT_CANCELED)
                                    },
                                    onStartListeningForOtp = { otpRetriever.start() },
                                )
                            }

                            is LoginDestination.SelectChild ->
                                SelectChildScreenRoot(
                                    viewModel = selectChildViewModel,
                                    authorizedChildren = currentDestination.authorizedChildren,
                                    onNavigateBack = { destination = LoginDestination.PhoneNumber },
                                    onFinishLogin = {
                                        Toaster.message(
                                            this@LoginActivity,
                                            R.string.login_successful_page_description,
                                        )
                                        finishLoginActivity(RESULT_CANCELED)
                                    },
                                )
                        }
                    }
                }
            }
        }
    }

    private fun initObservers() {
        phoneNumberViewModel.loginEnabled.observe(this) { enabled ->
            if (!enabled) showLoginDisabledDialog()
        }
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    when (destination) {
                        LoginDestination.PhoneNumber -> showMainActivity()
                        is LoginDestination.Otp -> destination = LoginDestination.PhoneNumber
                        is LoginDestination.SelectChild ->
                            destination = LoginDestination.PhoneNumber
                    }
                }
            },
        )
    }

    override fun onDestroy() {
        otpRetriever.stop()
        super.onDestroy()
    }

    private fun showLoginDisabledDialog() {
        DialogManager.showInformationDialog(
            context = this,
            message = getString(R.string.feature_disabled_dialog_text),
            positiveButtonTextRes = R.string.ok,
            onPositive = { finish() },
            onDismiss = { finish() },
        )
    }
}

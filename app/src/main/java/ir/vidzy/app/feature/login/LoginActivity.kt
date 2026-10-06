package ir.vidzy.app.feature.login

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.common.loginNavigationTransitionSpec
import ir.vidzy.app.feature.login.otp.OtpScreenRoot
import ir.vidzy.app.feature.login.otp.receiver.OtpRetrieverDelegate
import ir.vidzy.app.feature.login.phonenumber.LoginDestination
import ir.vidzy.app.feature.login.phonenumber.PhoneNumberScreenRoot
import ir.vidzy.app.feature.login.selectchild.SelectChildScreenRoot
import ir.vidzy.app.view.activity.BaseActivity
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.flow.MutableSharedFlow

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

    private var destination: LoginDestination by mutableStateOf(LoginDestination.PhoneNumber)
    private val receivedOtpCodes = MutableSharedFlow<String>(extraBufferCapacity = 1)
    private val otpRetriever: OtpRetrieverDelegate by lazy {
        OtpRetrieverDelegate(
            context = this,
            onOtpReceived = { otpCode ->
                receivedOtpCodes.tryEmit(otpCode)
            },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupBackHandler()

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
                                    onNavigateToOtp = { phoneNumber ->
                                        destination = LoginDestination.Otp(phoneNumber)
                                    },
                                    onNavigateBack = { showMainActivity() },
                                    onLoginDisabled = ::showLoginDisabledDialog,
                                )

                            is LoginDestination.Otp -> {
                                OtpScreenRoot(
                                    phoneNumber = currentDestination.phoneNumber,
                                    receivedOtpCodes = receivedOtpCodes,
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

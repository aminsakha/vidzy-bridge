package ir.kidzyland.story.feature.login

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.otp.OtpScreenRoot
import ir.kidzyland.story.feature.login.otp.receiver.OtpRetrieverDelegate
import ir.kidzyland.story.feature.login.phonenumber.PhoneNumberScreenRoot
import ir.kidzyland.story.feature.login.selectchild.SelectChildScreenRoot
import kotlinx.coroutines.flow.MutableSharedFlow

@Composable
fun LoginFlowScreen(
    onNavigateBack: () -> Unit,
    onLoginFinished: (successMessage: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val genericSuccessMessage = stringResource(R.string.login_success)
    var destination: LoginDestination by remember { mutableStateOf(LoginDestination.PhoneNumber) }
    val receivedOtpCodes = remember { MutableSharedFlow<String>(extraBufferCapacity = 1) }
    val otpRetrieverDelegate =
        remember(context.applicationContext) {
            OtpRetrieverDelegate(context.applicationContext) { otpCode ->
                receivedOtpCodes.tryEmit(otpCode)
            }
        }

    DisposableEffect(otpRetrieverDelegate) {
        onDispose { otpRetrieverDelegate.stop() }
    }

    BackHandler(enabled = destination !is LoginDestination.PhoneNumber) {
        otpRetrieverDelegate.stop()
        destination = LoginDestination.PhoneNumber
    }

    when (val currentDestination = destination) {
        LoginDestination.PhoneNumber ->
            PhoneNumberScreenRoot(
                modifier = modifier,
                onNavigateBack = onNavigateBack,
                onNavigateToOtp = { mobileNumber, expiresInSeconds ->
                    destination = LoginDestination.Otp(mobileNumber, expiresInSeconds)
                },
                onLoginDisabled = {
                    Toast.makeText(
                        context,
                        UiText.StringResource(R.string.login_unavailable_message).asString(context),
                        Toast.LENGTH_SHORT,
                    )
                        .show()
                    onNavigateBack()
                },
            )

        is LoginDestination.Otp ->
            OtpScreenRoot(
                modifier = modifier,
                phoneNumber = currentDestination.mobileNumber,
                expiresInSeconds = currentDestination.expiresInSeconds,
                receivedOtpCodes = receivedOtpCodes,
                onNavigateToPhoneNumber = {
                    otpRetrieverDelegate.stop()
                    destination = LoginDestination.PhoneNumber
                },
                onNavigateToSelectChild = { authorizedChildren ->
                    otpRetrieverDelegate.stop()
                    destination = LoginDestination.SelectChild(authorizedChildren)
                },
                onFinishLogin = { displayName ->
                    otpRetrieverDelegate.stop()
                    onLoginFinished(
                        displayName?.let { context.getString(R.string.login_success_with_name, it) }
                            ?: genericSuccessMessage
                    )
                },
                onStartListeningForOtp = otpRetrieverDelegate::start,
            )

        is LoginDestination.SelectChild ->
            SelectChildScreenRoot(
                modifier = modifier,
                authorizedChildren = currentDestination.authorizedChildren,
                onNavigateToPhoneNumber = {
                    destination = LoginDestination.PhoneNumber
                },
                onFinishLogin = { displayName ->
                    onLoginFinished(
                        context.getString(
                            R.string.login_success_with_name,
                            displayName
                        )
                    )
                },
            )
    }
}

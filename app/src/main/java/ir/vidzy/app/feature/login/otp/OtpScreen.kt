package ir.vidzy.app.feature.login.otp

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.appbar.VidzyAppBar
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.input.*
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.domain.model.User
import kotlinx.coroutines.flow.Flow

@Composable
fun OtpScreenRoot(
    viewModel: OtpViewModel = hiltViewModel(),
    phoneNumber: String,
    receivedOtpCodes: Flow<String>,
    onNavigateBack: () -> Unit,
    onNavigateToPhoneNumber: () -> Unit,
    onNavigateToSelectChild: (List<User>) -> Unit,
    onFinishLogin: () -> Unit,
    onStartListeningForOtp: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(receivedOtpCodes) {
        receivedOtpCodes.collect { otpCode ->
            onAction(OtpContract.Action.OtpCodeChanged(otpCode))
        }
    }

    LaunchedEffect(phoneNumber) {
        onAction(OtpContract.Action.InitializeOtpSession(phoneNumber = phoneNumber))
        if (phoneNumber.isNotBlank()) {
            onStartListeningForOtp()
        }
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            OtpContract.Effect.NavigateBack -> onNavigateBack()

            OtpContract.Effect.NavigateToPhoneNumber -> onNavigateToPhoneNumber()

            is OtpContract.Effect.NavigateToSelectChild ->
                onNavigateToSelectChild(effect.authorizedChildren)

            OtpContract.Effect.FinishLogin -> onFinishLogin()

            OtpContract.Effect.StartListeningForOtp -> onStartListeningForOtp()

            is OtpContract.Effect.ShowMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.error(context, text)
                }
            }
        }
    }

    OtpScreen(state = state, onAction = onAction)
}

@Composable
private fun OtpScreen(state: OtpContract.State, onAction: (OtpContract.Action) -> Unit) {
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .conditional(state.isLoading) { blur(8.dp) }
                    .background(VidzyTheme.colors.surfaceBackground)
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VidzyAppBar(
                modifier = Modifier
                    .padding(top = 16.dp, end = 16.dp, start = 16.dp)
                    .fillMaxWidth(),
                title = stringResource(R.string.login_request_otp_button),
                onBackClick = { onAction(OtpContract.Action.BackClicked) },
            )

            VidzySurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp),
                    text = stringResource(R.string.login_validate_code_sent_to, state.phoneNumber),
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = VidzyTheme.colors.textOnSurface,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 1,
                )

                VidzyIconButton(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 8.dp, start = 8.dp),
                    onClick = { onAction(OtpContract.Action.EditPhoneNumberClicked) },
                    buttonSpec = VidzyButtonSpec.Small,
                    style = VidzyButtonStyle.Icon.Tonal,
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.edit),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                )

                Column(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 50.dp, bottom = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(R.string.login_validate_code_description),
                            style =
                                VidzyTheme.typography.paragraphSmall.copy(
                                    color = VidzyTheme.colors.textBrand,
                                    textAlign = TextAlign.Center,
                                ),
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(24.dp))

                        VidzyInput(
                            value = state.otpCode,
                            onValueChange = { onAction(OtpContract.Action.OtpCodeChanged(it)) },
                            size = VidzyInputSize.Medium,
                            state = VidzyInputState.Code,
                            showLabel = true,
                            labelText =
                                stringResource(
                                    R.string.login_validate_send_code_again_timer,
                                    state.remainingSeconds,
                                ),
                            codeLength = OTP_CODE_LENGTH,
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done,
                                ),
                            keyboardActions =
                                KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        onAction(OtpContract.Action.SubmitOtp)
                                    }
                                ),
                        )
                    }
                    Spacer(Modifier.height(90.dp))
                    VidzyButton(
                        text =
                            stringResource(
                                if (state.canResendCode) {
                                    R.string.login_validate_resend_code_button
                                } else {
                                    R.string.login_request_otp_button
                                }
                            ),
                        onClick = {
                            focusManager.clearFocus()
                            onAction(OtpContract.Action.ResendOtpClicked)
                        },
                        style = VidzyButtonStyle.Text.Filled.Primary,
                        buttonSpec = VidzyButtonSpec.Medium,
                        enabled = state.canResendCode,
                    )
                }
            }
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Preview(name = "Otp Screen", showBackground = true, device = "id:Nexus S")
@Preview(name = "Otp Screen", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun OtpScreenDefaultPreview() {
    ProvideVidzyTheme {
        OtpScreen(
            state =
                OtpContract.State(
                    phoneNumber = "09121723170",
                    otpCode = "",
                    remainingSeconds = 105,
                    isLoading = false,
                ),
            onAction = {},
        )
    }
}

private const val OTP_CODE_LENGTH = 6

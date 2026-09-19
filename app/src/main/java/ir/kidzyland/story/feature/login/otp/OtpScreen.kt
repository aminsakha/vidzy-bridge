package ir.kidzyland.story.feature.login.otp

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.textfield.ParandeTextField
import ir.kidzyland.core.ui.components.textfield.ParandeTextFieldType
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.component.LoginCard
import ir.kidzyland.story.feature.login.component.LoginScreenScaffold
import ir.kidzyland.story.feature.login.model.AuthorizedChildNavigationData
import ir.kidzyland.story.feature.login.otp.receiver.OtpRetrieverDelegate
import kotlinx.coroutines.flow.MutableSharedFlow

@Composable
fun OtpScreenRoot(
    phoneNumber: String,
    expiresInSeconds: Int,
    onNavigateToPhoneNumber: () -> Unit,
    onNavigateToSelectChild: (List<AuthorizedChildNavigationData>) -> Unit,
    onFinishLogin: () -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current
    val receivedOtpCodes = remember { MutableSharedFlow<String>(extraBufferCapacity = 1) }
    val otpRetrieverDelegate =
        remember(context.applicationContext) {
            OtpRetrieverDelegate(context.applicationContext) { otpCode ->
                receivedOtpCodes.tryEmit(otpCode)
            }
        }

    DisposableEffect(otpRetrieverDelegate) {
        onDispose(otpRetrieverDelegate::stop)
    }

    LaunchedEffect(receivedOtpCodes) {
        receivedOtpCodes.collect { code ->
            viewModel.onAction(OtpContract.Action.OtpCodeChanged(code))
        }
    }

    LaunchedEffect(phoneNumber, expiresInSeconds) {
        viewModel.onAction(
            OtpContract.Action.InitializeOtpSession(phoneNumber, expiresInSeconds)
        )
        if (phoneNumber.isNotBlank()) otpRetrieverDelegate.start()
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            OtpContract.Effect.NavigateToPhoneNumber -> {
                otpRetrieverDelegate.stop()
                onNavigateToPhoneNumber()
            }
            OtpContract.Effect.NavigateToAboutUs -> {
                otpRetrieverDelegate.stop()
                onNavigateToAboutUs()
            }
            OtpContract.Effect.NavigateToPrivacyPolicy -> {
                otpRetrieverDelegate.stop()
                onNavigateToPrivacyPolicy()
            }
            is OtpContract.Effect.NavigateToSelectChild -> {
                otpRetrieverDelegate.stop()
                onNavigateToSelectChild(effect.authorizedChildren)
            }
            OtpContract.Effect.FinishLogin -> {
                otpRetrieverDelegate.stop()
                onFinishLogin()
            }
            OtpContract.Effect.StartListeningForOtp -> otpRetrieverDelegate.start()
            is OtpContract.Effect.ShowMessage -> {
                toastHost.show(effect.message, ParandeTopToastType.Error)
            }
        }
    }

    OtpScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
private fun OtpScreen(
    state: OtpContract.State,
    onAction: (OtpContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showResend = state.isSessionInitialized && state.remainingSeconds <= 0
    val cardHeight =
        when {
            showResend -> 278.dp
            state.hasOtpError -> 257.dp
            else -> 238.dp
        }

    LoginScreenScaffold(
        modifier = modifier,
        onBackClick = { onAction(OtpContract.Action.BackClicked) },
        onAboutUsClick = { onAction(OtpContract.Action.AboutUsClicked) },
        onPrivacyPolicyClick = { onAction(OtpContract.Action.PrivacyPolicyClicked) },
    ) {
        LoginCard(modifier = Modifier.animateContentSize().height(cardHeight)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 49.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.login_otp_title),
                    style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.login_otp_description, state.phoneNumber),
                    modifier =
                        Modifier.fillMaxWidth().clickable(
                            enabled = !state.isLoading,
                            onClick = {
                                onAction(OtpContract.Action.EditPhoneNumberClicked)
                            },
                        ),
                    style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    ParandeTextField(
                        value = state.otpCode,
                        onValueChange = { onAction(OtpContract.Action.OtpCodeChanged(it)) },
                        modifier = Modifier.width(215.dp),
                        helperText =
                            if (state.hasOtpError) {
                                stringResource(R.string.login_otp_error_invalid)
                            } else {
                                stringResource(
                                    R.string.login_otp_countdown,
                                    state.formattedCountdown,
                                )
                            },
                        isError = state.hasOtpError,
                        type = ParandeTextFieldType.Code,
                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done,
                            ),
                    )
                }

                Crossfade(targetState = showResend, label = "OtpResend") { isResendVisible ->
                    if (isResendVisible) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.login_otp_not_received),
                                    style = ParandeTheme.typography.overlineSmall,
                                    color = ParandeTheme.colors.textOnSurface,
                                )
                                ParandeButton(
                                    text = stringResource(R.string.login_otp_resend),
                                    onClick = {
                                        onAction(OtpContract.Action.ResendClicked)
                                    },
                                    style = ParandeButtonStyle.Text,
                                    color = ParandeButtonColor.Tertiary,
                                    size = ParandeButtonSize.Tiny,
                                    enabled = state.canResend,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                ParandeButton(
                    text = stringResource(R.string.login_continue),
                    onClick = { onAction(OtpContract.Action.SubmitClicked) },
                    modifier = Modifier.width(215.dp),
                    size = ParandeButtonSize.Small,
                    enabled = state.canSubmit || state.isLoading,
                    loading = state.isLoading,
                )
            }
        }
    }
}

@Preview(name = "کد تأیید - پیش‌فرض", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun OtpDefaultPreview() {
    ProvideParandeTheme {
        OtpScreen(
            state =
                OtpContract.State(
                    phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                    isSessionInitialized = true,
                    remainingSeconds = 97,
                    formattedCountdown = "01 : 37",
                    canResend = false,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "کد تأیید - واردشده", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun OtpEnteredPreview() {
    ProvideParandeTheme {
        OtpScreen(
            state =
                OtpContract.State(
                    phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                    otpCode = "123456",
                    isSessionInitialized = true,
                    remainingSeconds = 27,
                    formattedCountdown = "00 : 27",
                    canSubmit = true,
                    canResend = false,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "کد تأیید - خطا", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun OtpErrorPreview() {
    ProvideParandeTheme {
        OtpScreen(
            state =
                OtpContract.State(
                    phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                    otpCode = "123",
                    isSessionInitialized = true,
                    remainingSeconds = 45,
                    formattedCountdown = "00 : 45",
                    hasOtpError = true,
                    canResend = false,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "کد تأیید - ارسال مجدد", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun OtpResendPreview() {
    ProvideParandeTheme {
        OtpScreen(
            state =
                OtpContract.State(
                    phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                    isSessionInitialized = true,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "کد تأیید - در حال بارگذاری", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun OtpLoadingPreview() {
    ProvideParandeTheme {
        OtpScreen(
            state =
                OtpContract.State(
                    phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                    otpCode = "123456",
                    isSessionInitialized = true,
                    remainingSeconds = 27,
                    formattedCountdown = "00 : 27",
                    isLoading = true,
                    canResend = false,
                ),
            onAction = {},
        )
    }
}

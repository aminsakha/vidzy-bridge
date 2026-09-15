package ir.kidzyland.story.feature.login.otp

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.textfield.ParandeTextField
import ir.kidzyland.core.ui.components.textfield.ParandeTextFieldType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.component.LoginCard
import ir.kidzyland.story.feature.login.component.LoginScreenScaffold
import kotlinx.coroutines.flow.Flow

@Composable
fun OtpScreenRoot(
    phoneNumber: String,
    expiresInSeconds: Int,
    receivedOtpCodes: Flow<String>,
    onNavigateToPhoneNumber: () -> Unit,
    onNavigateToSelectChild: (List<User>) -> Unit,
    onFinishLogin: (displayName: String?) -> Unit,
    onStartListeningForOtp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(receivedOtpCodes) {
        receivedOtpCodes.collect { code ->
            viewModel.onAction(OtpContract.Action.OtpCodeChanged(code))
        }
    }

    LaunchedEffect(phoneNumber, expiresInSeconds) {
        viewModel.onAction(
            OtpContract.Action.InitializeOtpSession(phoneNumber, expiresInSeconds)
        )
        if (phoneNumber.isNotBlank()) onStartListeningForOtp()
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            OtpContract.Effect.NavigateToPhoneNumber -> onNavigateToPhoneNumber()
            is OtpContract.Effect.NavigateToSelectChild ->
                onNavigateToSelectChild(effect.authorizedChildren)
            is OtpContract.Effect.FinishLogin -> onFinishLogin(effect.displayName)
            OtpContract.Effect.StartListeningForOtp -> onStartListeningForOtp()
            is OtpContract.Effect.ShowMessage -> {
                val message = effect.message.asString(context)
                if (message.isNotBlank()) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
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
    val showResend = state.remainingSeconds <= 0
    val cardHeight =
        when {
            showResend -> 278.dp
            state.hasOtpError -> 257.dp
            state.otpCode.isNotEmpty() -> 246.dp
            else -> 238.dp
        }

    LoginScreenScaffold(
        modifier = modifier,
        onBackClick = { onAction(OtpContract.Action.BackClicked) },
    ) {
        LoginCard(modifier = Modifier.height(cardHeight)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 49.dp, vertical = 24.dp),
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
                                formatOtpCountdown(state.remainingSeconds),
                            )
                        },
                    enabled = !state.isLoading,
                    isError = state.hasOtpError,
                    type = ParandeTextFieldType.Code,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done,
                        ),
                )

                if (showResend) {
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
                            onClick = { onAction(OtpContract.Action.ResendClicked) },
                            style = ParandeButtonStyle.Text,
                            color = ParandeButtonColor.Tertiary,
                            size = ParandeButtonSize.Tiny,
                            enabled = state.canResend,
                        )
                    }
                }

                Spacer(Modifier.height(if (showResend) 16.dp else 16.dp))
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
            state = OtpContract.State(phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹", remainingSeconds = 97),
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
                    remainingSeconds = 27,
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
                    remainingSeconds = 45,
                    hasOtpError = true,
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
            state = OtpContract.State(phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹"),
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
                    remainingSeconds = 27,
                    isLoading = true,
                ),
            onAction = {},
        )
    }
}

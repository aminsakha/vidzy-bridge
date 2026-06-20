package ir.vidzy.tv.login.enterOtp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.components.input.VidzyInput
import ir.kidzyland.core.ui.components.input.VidzyInputSize
import ir.kidzyland.core.ui.components.input.VidzyInputState
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.login.enterOtp.EnterOtpViewModel.Event

@Composable
fun EnterOtpCodeScreen(phoneNumber: String, requestOtpNumber: Int) {
    val viewModel = hiltViewModel<EnterOtpViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.setMobileNumberAndOtpTimer(phoneNumber, requestOtpNumber) }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> toast.showToast(event.message)
            Event.NavigateToProfileScreen -> navigation.navigate(Screen.Profile.route)
            Event.NavigateToSelectChildScreen -> navigation.navigate(Screen.SelectedChild.route)
        }
    }

    EnterOtpCodeScreenContent(
        state = state,
        onValueChange = viewModel::setOtpCode,
        onSendClicked = { viewModel.confirmParentOtpCode() },
        onSendCodeAgain = {
            if (state.canSendCodeAgain) {
                toast.showToast(
                    VidzyToastModel(textRes = R.string.please_wait, state = VidzyToastState.Error)
                )
                viewModel.sendCodeAgain()
            }
        },
    )
}

@Composable
fun EnterOtpCodeScreenContent(
    state: EnterOtpViewModel.State,
    onValueChange: (String) -> Unit,
    onSendClicked: (String) -> Unit,
    onSendCodeAgain: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    LaunchedEffect(state.otpCode) { if (state.otpCode.length == 6) onSendClicked(state.otpCode) }

    MainBackground {
        VidzyDialog(size = VidzyDialogSize.Small, sizeMode = DialogSizeMode.WrapHeight) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 42.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.login_import_otp_title_text),
                    style = VidzyTheme.typography.paragraphSmall,
                    color = VidzyTheme.colors.textBrand,
                )

                VidzyInput(
                    value = state.otpCode,
                    onValueChange = onValueChange,
                    modifier =
                        Modifier
                            .padding(top = 20.dp)
                            .tvFocusableScale()
                            .focusRequester(focusRequester),
                    size = VidzyInputSize.Medium,
                    state = VidzyInputState.Code,
                    showLabel = true,
                    codeLength = 6,
                    labelText =
                        stringResource(
                            R.string.login_validate_send_code_again_timer,
                            state.secondsToSendCodeAgain.toString(),
                        ),
                )

                VidzyButton(
                    text = stringResource(R.string.login_validate_send_code_again),
                    modifier =
                        Modifier
                            .padding(top = 20.dp)
                            .tvFocusableScale()
                            .noRippleClick {
                                onSendCodeAgain()
                            },
                    enabled = state.secondsToSendCodeAgain == 0,
                    buttonSpec = VidzyButtonSpec.Medium,
                    onClick = onSendCodeAgain,
                )
            }
        }
    }
}

package ir.vidzy.tv.login.enterPhoneNum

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
import androidx.compose.ui.tooling.preview.Preview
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
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.dialogs.FeatureDisableDialog
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.login.enterPhoneNum.EnterPhoneNumberViewModel.Event

@Composable
fun EnterPhoneNumberScreen() {
    val viewModel = hiltViewModel<EnterPhoneNumberViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> {
                toast.showToast(event.message)
            }

            Event.NavigateToProfileScreen -> navigation.navigate(Screen.Profile.route)

            is Event.NavigateToEnterOtpScreen ->
                navigation.navigate(Screen.EnterOtpCode.withArg(event.phoneNumber, event.otpTimer))
        }
    }

    EnterPhoneNumberScreenContent(
        state = state,
        onChangeValue = viewModel::setMobileNumber,
        onSendClick = viewModel::requestForOtpCode,
        onCloseLoginClick = { navigation.popBackStack() }
    )
}

@Composable
fun EnterPhoneNumberScreenContent(
    state: EnterPhoneNumberViewModel.State,
    onChangeValue: (String) -> Unit,
    onSendClick: () -> Unit,
    onCloseLoginClick: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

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
                    text = stringResource(R.string.login_import_phone_number_title_text),
                    style = VidzyTheme.typography.paragraphSmall,
                    color = VidzyTheme.colors.textBrand,
                )

                VidzyInput(
                    value = state.mobileNumber,
                    onValueChange = onChangeValue,
                    modifier =
                        Modifier
                            .padding(top = 20.dp)
                            .tvFocusableScale()
                            .focusRequester(focusRequester),
                    size = VidzyInputSize.Medium,
                    state = VidzyInputState.Default,
                    showLabel = false,
                    prefixText = "09",
                )

                VidzyButton(
                    text = stringResource(R.string.Button_send_text),
                    modifier =
                        Modifier
                            .padding(top = 20.dp)
                            .tvFocusableScale()
                            .noRippleClick {
                                onSendClick()
                            },
                    buttonSpec = VidzyButtonSpec.Medium,
                    onClick = onSendClick,
                )
            }
        }

        if (!state.loginEnabled) {
            FeatureDisableDialog { onCloseLoginClick() }
        }
    }
}

@Preview
@Composable
private fun EnterPhoneNumberScreenPreview() {
    ProvideVidzyTheme {
        EnterPhoneNumberScreenContent(
            state = EnterPhoneNumberViewModel.State(),
            onChangeValue = {},
            onSendClick = {},
            onCloseLoginClick = {}
        )
    }
}

package ir.vidzy.app.feature.login.phonenumber

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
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

@Composable
fun PhoneNumberScreenRoot(
    viewModel: PhoneNumberViewModel = hiltViewModel(),
    onNavigateToOtp: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onLoginDisabled: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(state.isLoginEnabled) {
        if (state.isLoginEnabled == false) {
            onLoginDisabled()
        }
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is PhoneNumberContract.Effect.NavigateToOtp -> onNavigateToOtp(effect.phoneNumber)

            PhoneNumberContract.Effect.NavigateBack -> onNavigateBack()

            is PhoneNumberContract.Effect.ShowMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.error(context, text)
                }
            }
        }
    }

    PhoneNumberScreen(state = state, onAction = onAction)
}

@Composable
private fun PhoneNumberScreen(
    state: PhoneNumberContract.State,
    onAction: (PhoneNumberContract.Action) -> Unit,
) {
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
                title = stringResource(R.string.login_phone_number_app_bar_title),
                onBackClick = { onAction(PhoneNumberContract.Action.BackClicked) },
            )

            VidzySurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, start = 16.dp, end = 16.dp)
            ) {
                Column(
                    modifier =
                        Modifier.padding(top = 50.dp, bottom = 36.dp, end = 40.dp, start = 40.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        text = stringResource(R.string.login_phone_number_title),
                        style =
                            VidzyTheme.typography.paragraphSmall.copy(
                                color = VidzyTheme.colors.textBrand,
                                textAlign = TextAlign.Center,
                            ),
                        maxLines = 1,
                    )

                    VidzyInput(
                        value = state.phoneNumber,
                        onValueChange = {
                            onAction(PhoneNumberContract.Action.PhoneNumberChanged(it))
                        },
                        modifier = Modifier,
                        size = VidzyInputSize.Medium,
                        state =
                            if (state.hasPhoneNumberError) {
                                VidzyInputState.Error
                            } else {
                                VidzyInputState.Default
                            },
                        showLabel = state.hasPhoneNumberError,
                        labelText = state.textInputErrorLabel?.asString() ?: "",
                        prefixText = stringResource(R.string.login_phone_number_prefix),
                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                        keyboardActions =
                            KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    onAction(PhoneNumberContract.Action.SubmitButtonClicked)
                                }
                            ),
                    )

                    Spacer(Modifier.height(90.dp))

                    VidzyButton(
                        text = stringResource(R.string.login_request_otp_button),
                        onClick = {
                            focusManager.clearFocus()
                            onAction(PhoneNumberContract.Action.SubmitButtonClicked)
                        },
                        style = VidzyButtonStyle.Text.Filled.Primary,
                        buttonSpec = VidzyButtonSpec.Medium,
                        enabled = state.isSubmitButtonEnabled && !state.isLoading,
                    )
                }
            }
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Preview(name = "Phone Number Screen", showBackground = true, device = "id:Nexus S")
@Preview(name = "Phone Number Screen", showBackground = true)
@Composable
private fun PhoneNumberScreenPreview() {
    ProvideVidzyTheme {
        PhoneNumberScreen(
            state =
                PhoneNumberContract.State(
                    phoneNumber = "09123456789",
                    isSubmitButtonEnabled = true,
                    isLoading = false,
                ),
            onAction = {},
        )
    }
}

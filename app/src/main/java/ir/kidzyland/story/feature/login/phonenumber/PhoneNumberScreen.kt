package ir.kidzyland.story.feature.login.phonenumber

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.FeatureUnavailableDialog
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.textfield.ParandeTextField
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.component.LoginCard
import ir.kidzyland.story.feature.login.component.LoginScreenScaffold
import ir.kidzyland.story.util.compose.rememberInitialFocusRequester
import ir.kidzyland.core.ui.R as CoreUiR

@Composable
fun PhoneNumberScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToOtp: (mobileNumber: String, expiresInSeconds: Int) -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PhoneNumberViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current

    LaunchedEffect(state.isLoginEnabled) {
        if (state.isLoginEnabled == true) {
            viewModel.onAction(PhoneNumberContract.Action.InitialDataRequested)
        }
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            PhoneNumberContract.Effect.NavigateBack -> onNavigateBack()
            PhoneNumberContract.Effect.NavigateToAboutUs -> onNavigateToAboutUs()
            PhoneNumberContract.Effect.NavigateToPrivacyPolicy -> onNavigateToPrivacyPolicy()
            is PhoneNumberContract.Effect.NavigateToOtp ->
                onNavigateToOtp(effect.mobileNumber, effect.expiresInSeconds)
            is PhoneNumberContract.Effect.ShowMessage -> {
                toastHost.show(effect.message, ParandeTopToastType.Error)
            }
        }
    }

    when (state.isLoginEnabled) {
        null -> Box(
            modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
            contentAlignment = Alignment.Center,
        ) {
            ParandeLoadingIndicator()
        }
        false -> FeatureUnavailableDialog(onBack = onNavigateBack)
        true -> PhoneNumberScreen(state, viewModel::onAction, modifier)
    }
}

@Composable
private fun PhoneNumberScreen(
    state: PhoneNumberContract.State,
    onAction: (PhoneNumberContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = rememberInitialFocusRequester(enabled = !state.isLoading)
    LoginScreenScaffold(
        modifier = modifier,
        onBackClick = { onAction(PhoneNumberContract.Action.BackClicked) },
        onAboutUsClick = { onAction(PhoneNumberContract.Action.AboutUsClicked) },
        onPrivacyPolicyClick = {
            onAction(PhoneNumberContract.Action.PrivacyPolicyClicked)
        },
    ) {
        LoginCard(
            modifier =
                Modifier.animateContentSize()
                    .heightIn(min = if (state.hasValidationError) 214.dp else 195.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 49.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.login_phone_title),
                    style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                ParandeTextField(
                    value = state.mobileNumber,
                    onValueChange = {
                        onAction(PhoneNumberContract.Action.MobileNumberChanged(it))
                    },
                    modifier = Modifier.width(215.dp).focusRequester(focusRequester),
                    label = stringResource(R.string.login_phone_placeholder),
                    helperText =
                        stringResource(R.string.login_phone_error)
                            .takeIf { state.hasValidationError },
                    leadingIcon = CoreUiR.drawable.ic_parande_text_field_phone,
                    enabled = !state.isLoading,
                    isError = state.hasValidationError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                Spacer(Modifier.height(16.dp))
                ParandeButton(
                    text = stringResource(R.string.login_continue),
                    onClick = rememberParandeClickAfterPress(
                        onClick = { onAction(PhoneNumberContract.Action.SubmitClicked) },
                        enabled = state.canSubmit && !state.isLoading,
                    ),
                    modifier = Modifier.width(215.dp),
                    size = ParandeButtonSize.Small,
                    enabled = state.canSubmit || state.isLoading,
                    loading = state.isLoading,
                )
            }
        }
    }
}

@Preview(name = "4. Large", widthDp = 448, heightDp = 998)
@Composable
private fun PhoneNumberScreenPreview(
    @PreviewParameter(PhoneNumberPreviewProvider::class) scenario: PhoneNumberPreviewScenario,
) {
    ProvideParandeTheme {
        PhoneNumberScreen(state = scenario.state, onAction = {})
    }
}

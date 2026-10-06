package ir.vidzy.app.feature.subscriptions.successpayment

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.progress.VidzyLinearProgress
import ir.kidzyland.core.ui.components.toast.*
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.common.component.DelayedAnimatedVisibility
import ir.vidzy.app.feature.subscriptions.successpayment.component.SubscriptionPaymentReceipt
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import kotlinx.coroutines.delay

@Composable
fun SuccessPaymentScreenRoot(
    viewModel: SuccessPaymentViewModel = hiltViewModel(),
    receipt: SubscriptionPaymentReceiptModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(receipt) {
        onAction(SuccessPaymentContract.Action.SetReceipt(receipt))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            SuccessPaymentContract.Effect.NavigateBack -> onNavigateBack()
        }
    }

    SuccessPaymentScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun SuccessPaymentScreen(
    state: SuccessPaymentContract.State,
    onAction: (SuccessPaymentContract.Action) -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(1000)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 7000)
        )
        onAction(SuccessPaymentContract.Action.BackClicked)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .conditional(state.isLoading) { blur(8.dp) }
                    .background(VidzyTheme.colors.surfaceBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            VidzyIconButton(
                onClick = { onAction(SuccessPaymentContract.Action.BackClicked) },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_back_transparent),
                        tint = VidzyTheme.colors.brandPrimary,
                        contentDescription = null
                    )
                },
                style = VidzyButtonStyle.Icon.Tonal,
                buttonSpec = VidzyButtonSpec.Small,
                modifier = Modifier.align(Alignment.End)
            )

            DelayedAnimatedVisibility(200) {
                Image(
                    painter = painterResource(R.drawable.bg_not_found_purchase_history),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 40.dp)
                        .size(140.dp)
                )
            }

            DelayedAnimatedVisibility(400) {
                VidzyToast(
                    text = stringResource(R.string.subscription_payment_success_status_message_text),
                    size = VidzyToastSize.Medium,
                    showCloseIcon = false,
                    state = VidzyToastState.Success,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp)
                )
            }

            DelayedAnimatedVisibility(600) {
                state.subscriptionPayment?.let { subscriptionPayment ->
                    SubscriptionPaymentReceipt(
                        modifier = Modifier.padding(top = 32.dp),
                        data = subscriptionPayment
                    )
                }
            }

            DelayedAnimatedVisibility(800) {
                Text(
                    text = stringResource(R.string.subscription_navigate_after_7_second_text),
                    style = VidzyTheme.typography.titleSmall,
                    color = VidzyTheme.colors.textOnPrimary,
                    modifier = Modifier.padding(top = 52.dp)
                )
            }

            DelayedAnimatedVisibility(1000) {
                VidzyLinearProgress(
                    progress = progress.value,
                    modifier = Modifier
                        .padding(top = 22.dp)
                        .fillMaxWidth(),
                    showPercent = false,
                )
            }

            DelayedAnimatedVisibility(1200) {
                VidzyButton(
                    text = stringResource(R.string.Button_back_text),
                    onClick = { onAction(SuccessPaymentContract.Action.BackClicked) },
                    style = VidzyButtonStyle.Text.Tonal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 65.dp),
                    buttonSpec = VidzyButtonSpec.Medium
                )
            }
        }
    }
}

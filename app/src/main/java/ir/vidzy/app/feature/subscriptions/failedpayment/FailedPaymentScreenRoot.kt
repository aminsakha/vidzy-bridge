package ir.vidzy.app.feature.subscriptions.failedpayment

import android.app.Activity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.components.toast.VidzyToast
import ir.kidzyland.core.ui.components.toast.VidzyToastSize
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.common.component.DelayedAnimatedVisibility
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionPlanItemModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import ir.vidzy.app.util.extension.openUrlInBrowser

@Composable
fun FailedPaymentScreenRoot(
    plans: List<SubscriptionPlanItemModel>,
    bill: SubscriptionBillModel?,
    onNavigateToSuccess: (SubscriptionPaymentReceiptModel) -> Unit,
    onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<FailedPaymentViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    LaunchedEffect(plans) {
        onAction(
            FailedPaymentContract.Action.SetInitialData(
                bill = bill,
                plans = plans,
                voucher = "",
                entityId = null,
                redirectUrl = null
            )
        )
    }

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            FailedPaymentContract.Effect.NavigateBack -> onNavigateBack()
            is FailedPaymentContract.Effect.NavigateToSuccess -> onNavigateToSuccess(effect.receipt)
            is FailedPaymentContract.Effect.OpenBrowser -> {
                (context as? Activity)?.openUrlInBrowser(effect.url)
            }
        }
    }

    FailedPaymentScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun FailedPaymentScreen(
    state: FailedPaymentContract.State,
    onAction: (FailedPaymentContract.Action) -> Unit
) {
    val context = LocalContext.current
    val registryOwner = LocalActivityResultRegistryOwner.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .conditional(state.isLoading) { blur(8.dp) }
                .background(VidzyTheme.colors.surfaceBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VidzyIconButton(
                onClick = { onAction(FailedPaymentContract.Action.BackClicked) },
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
                    painter = painterResource(R.drawable.bg_problem_purple),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 40.dp)
                        .size(140.dp)
                )
            }

            DelayedAnimatedVisibility(400) {
                VidzyToast(
                    text = stringResource(R.string.subscription_payment_failed_status_message_text),
                    size = VidzyToastSize.Medium,
                    showCloseIcon = false,
                    state = VidzyToastState.Error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp)
                )
            }

            DelayedAnimatedVisibility(600) {
                VidzyDialog(
                    modifier = Modifier
                        .padding(top = 32.dp)
                        .fillMaxWidth(),
                    sizeMode = DialogSizeMode.WrapHeight
                ) {
                    Text(
                        text = stringResource(R.string.subscription_payment_failed_text),
                        style = VidzyTheme.typography.paragraphSmall,
                        color = VidzyTheme.colors.textBrand,
                        modifier = Modifier
                            .padding(vertical = 24.dp)
                            .padding(horizontal = 22.dp)
                    )
                }
            }

            DelayedAnimatedVisibility(600) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    VidzyButton(
                        text = stringResource(R.string.Button_retry_text),
                        onClick = {
                            registryOwner?.activityResultRegistry?.let { registry ->
                                onAction(
                                    FailedPaymentContract.Action.RetryClicked(
                                        context,
                                        registry
                                    )
                                )
                            }
                        },
                        style = VidzyButtonStyle.Text.Tonal,
                        buttonSpec = VidzyButtonSpec.Medium
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    VidzyButton(
                        text = stringResource(R.string.Button_back_text),
                        onClick = { onAction(FailedPaymentContract.Action.BackClicked) },
                        style = VidzyButtonStyle.Text.Tonal,
                        buttonSpec = VidzyButtonSpec.Medium
                    )
                }
            }
        }
        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Preview
@Composable
private fun FailedPaymentScreenPreview() {
    ProvideVidzyTheme {
        FailedPaymentScreen(
            state = FailedPaymentContract.State(),
            onAction = {}
        )
    }
}

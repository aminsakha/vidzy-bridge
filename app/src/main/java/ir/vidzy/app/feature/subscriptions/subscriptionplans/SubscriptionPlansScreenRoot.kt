package ir.vidzy.app.feature.subscriptions.subscriptionplans

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.dialog.LoginDialog
import ir.kidzyland.core.ui.components.input.VidzyInput
import ir.kidzyland.core.ui.components.input.VidzyInputState
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.LoginActivity
import ir.vidzy.app.feature.subscriptions.subscriptionbill.SubscriptionBillDialogScreenRoot
import ir.vidzy.app.feature.subscriptions.subscriptionplans.component.*
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionPlanItemModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.delay

@Composable
fun SubscriptionPlansScreenRoot(
    viewModel: SubscriptionPlansViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToSuccess: (SubscriptionPaymentReceiptModel) -> Unit,
    onNavigateToError: (List<SubscriptionPlanItemModel>, SubscriptionBillModel?) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(Unit) {
        onAction(SubscriptionPlansContract.Action.GetSubSubscriptionsList)
    }

    LaunchedEffect(state.isSubscriptionEnabled) {
        if (state.isSubscriptionEnabled == false) {
            DialogManager.showInformationDialog(
                context = context,
                message = context.getString(R.string.feature_disabled_dialog_text),
                positiveButtonTextRes = R.string.ok,
                onPositive = onNavigateBack,
                onDismiss = onNavigateBack,
            )
        }
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is SubscriptionPlansContract.Effect.ShowErrorMessage -> {
                Toaster.error(context, effect.message.asString(context))
            }
            is SubscriptionPlansContract.Effect.ShowMessage -> {
                Toaster.message(context, effect.message.asString(context))
            }
            is SubscriptionPlansContract.Effect.NavigateBack -> onNavigateBack()
            is SubscriptionPlansContract.Effect.NavigateToSuccess -> onNavigateToSuccess(effect.receipt)
            is SubscriptionPlansContract.Effect.ShowLogin -> {
                context.startActivity(Intent(context, LoginActivity::class.java))
            }
            is SubscriptionPlansContract.Effect.NavigateToError -> onNavigateToError(
                effect.plans,
                effect.bill
            )
        }
    }

    if (state.isSubscriptionEnabled == true) {
        SubscriptionPlansScreen(state = state, onAction = onAction)
    }
}

@Composable
private fun SubscriptionPlansScreen(
    state: SubscriptionPlansContract.State,
    onAction: (SubscriptionPlansContract.Action) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .conditional(state.isBlur) { blur(8.dp) }
                .background(VidzyTheme.colors.surfaceBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VidzyIconButton(
                onClick = { onAction(SubscriptionPlansContract.Action.BackClicked) },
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

            SubscriptionHeader()
            Spacer(modifier = Modifier.height(60.dp))
            Text(
                text = stringResource(R.string.subscription_list_title),
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textOnPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))

            state.plansList.forEachIndexed { index, plan ->
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { delay(index * 80L); visible = true }
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 3 })
                ) {
                    SubscriptionPlanItem(
                        data = plan,
                        onItemClick = { onAction(SubscriptionPlansContract.Action.OnPlanCLicked(plan)) })
                }
            }

            VidzyInput(
                value = state.voucher,
                onValueChange = { onAction(SubscriptionPlansContract.Action.OnVoucherChanged(it)) },
                showLabel = false,
                prefixText = stringResource(R.string.subscription_voucher_hint_text),
                state = VidzyInputState.Plain,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
            )

            VidzyButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                text = stringResource(R.string.subscription_voucher_button),
                onClick = { onAction(SubscriptionPlansContract.Action.SubmitVoucher) },
                style = VidzyButtonStyle.Text.Filled.Secondary,
                buttonSpec = VidzyButtonSpec.Large
            )
        }

        if (state.showBillDialog && state.bill != null) {
            SubscriptionBillDialogScreenRoot(
                data = state.bill,
                voucher = state.voucher,
                onDismissRequest = { onAction(SubscriptionPlansContract.Action.DismissBillDialog) },
                onNavigateToSuccess = { receipt ->
                    onAction(SubscriptionPlansContract.Action.ShowPaymentSuccessScreen(receipt))
                },
                onNavigateToError = {
                    onAction(
                        SubscriptionPlansContract.Action.ShowPaymentErrorScreen(
                            state.plansList,
                            state.bill
                        )
                    )
                }
            )
        }

        if (state.showActiveSubscriptionDialog && state.activeSubscription != null) {
            ActiveSubscriptionDialog(
                subscriptionName = state.activeSubscription.name,
                remainTimer = state.remainTimer,
                onDismiss = { onAction(SubscriptionPlansContract.Action.BackClicked) }
            )
        }

        if (state.showZipadDialog) {
            ZypodCollaborationDialog(
                onDismiss = { onAction(SubscriptionPlansContract.Action.BackClicked) }
            )
        }

        if (state.showLoginDialog) {
            LoginDialog(
                onLoginClick = { onAction(SubscriptionPlansContract.Action.OnLoginClicked) },
                onDismissRequest = { onAction(SubscriptionPlansContract.Action.DismissLoginDialog) }
            )
        }

        if (state.isLoading) VidzyLoadingOverlay()
    }
}

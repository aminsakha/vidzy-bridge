package ir.vidzy.app.feature.subscriptions.bill

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.mvi.CollectSideEffect

@Composable
fun SubscriptionBillDialogScreenRoot(
    onDismissRequest: () -> Unit
) {
    val vm = hiltViewModel<SubscriptionBillViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    LaunchedEffect(Unit) {

    }

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            SubscriptionBillContract.Effect.DismissDialog -> onDismissRequest()
        }
    }

    SubscriptionBillDialogScreen(
        state = state,
        onAction = onAction
    )

}

@Composable
private fun SubscriptionBillDialogScreen(
    state: SubscriptionBillContract.State,
    onAction: (SubscriptionBillContract.Action) -> Unit
) {

    VidzyDialog(
        onDismissRequest = { onAction(SubscriptionBillContract.Action.OnDismissRequest) },
        size = VidzyDialogSize.Medium
    ) {

    }

}
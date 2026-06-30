package ir.vidzy.app.feature.subscriptions.subscriptionbill

import android.app.Activity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.toCurrency
import ir.vidzy.app.view.widget.Toaster

@Composable
fun SubscriptionBillDialogScreenRoot(
    vm: SubscriptionBillViewModel,
    data: SubscriptionBillModel,
    onDismissRequest: () -> Unit,
    onNavigateToSuccess: () -> Unit
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onAction(SubscriptionBillContract.Action.SetBillData(data))
    }

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            is SubscriptionBillContract.Effect.ShowErrorMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.error(context, text)
                }
            }

            is SubscriptionBillContract.Effect.ShowMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.message(context, text)
                }
            }

            SubscriptionBillContract.Effect.ShowLogin -> {
                // Navigate to Login screen
            }

            SubscriptionBillContract.Effect.NavigateToSuccess -> {
                Toaster.message(context, context.getString(R.string.subscription_plan_activated))
                onDismissRequest()
                onNavigateToSuccess()
            }
        }
    }

    SubscriptionBillDialog(
        state = state,
        onDismissRequest = onDismissRequest,
        onAction = onAction
    )
}

@Composable
private fun SubscriptionBillDialog(
    state: SubscriptionBillContract.State,
    onAction: (SubscriptionBillContract.Action) -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val registryOwner = LocalActivityResultRegistryOwner.current

    VidzyCommonDialog(
        confirmButtonText = stringResource(R.string.subscription_voucher_action_button),
        size = VidzyDialogSize.Medium,
        onDismissRequest = onDismissRequest,
        onConfirmClick = {
            registryOwner?.activityResultRegistry?.let { registry ->
                onAction(SubscriptionBillContract.Action.BuySubscription(context, registry))
            }
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.subscription_plan_price,
                            state.bill?.price?.toCurrency() ?: ""
                        ),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand,
                    )

                    Text(
                        text = ":${state.bill?.name}",
                        style = VidzyTheme.typography.titleSmall,
                        color = VidzyTheme.colors.textOnSurface
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(VidzyTheme.colors.borderVariant)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.subscription_plan_price,
                            state.bill?.discountPrice?.toCurrency() ?: ""
                        ),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )

                    Text(
                        text = stringResource(R.string.subscription_invoice_discount_label),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(VidzyTheme.colors.borderVariant)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.subscription_plan_price,
                            state.bill?.taxPrice?.toCurrency() ?: ""
                        ),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )

                    Text(
                        text = stringResource(R.string.subscription_voucher_tax_title),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(VidzyTheme.colors.borderVariant)
                )

                Text(
                    text = stringResource(
                        R.string.subscription_final_payment_price,
                        state.bill?.finalPrice?.toCurrency() ?: ""
                    ),
                    style = VidzyTheme.typography.titleMedium,
                    color = VidzyTheme.colors.textOnSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp)
                        .background(VidzyTheme.colors.primaryContainer)
                        .padding(vertical = 10.dp)
                )

            }
        }
    )

    if (state.showMarketNotInstalledDialog) {
        VidzyCommonDialog(
            size = VidzyDialogSize.Small,
            title = stringResource(
                R.string.subscription_market_not_installed_title,
                state.marketName
            ),
            description = stringResource(
                R.string.subscription_market_not_installed_message,
                state.marketName
            ),
            confirmButtonText = stringResource(R.string.button_confirm_text),
            deniedButtonText = stringResource(R.string.button_cancel_text),
            onDismissRequest = {
                onAction(SubscriptionBillContract.Action.DismissMarketDialog)
            },
            onConfirmClick = {
                val installUrl = when (BuildConfig.FLAVOR) {
                    SubscriptionBillViewModel.FLAVOR_BAZAAR -> "https://cafebazaar.ir/install"
                    SubscriptionBillViewModel.FLAVOR_MYKET -> "https://myket.ir/download"
                    else -> ""
                }
                if (installUrl.isNotEmpty()) {
                    (context as? Activity)?.openUrlInBrowser(installUrl)
                }
                onAction(SubscriptionBillContract.Action.DismissMarketDialog)
            },
            onDeniedClick = {
                onAction(SubscriptionBillContract.Action.DismissMarketDialog)
            }
        )
    }

}

@Preview
@Composable
private fun VidzyCommonDialogScreenRootPreview() {
    ProvideVidzyTheme {
        SubscriptionBillDialog(
            state = SubscriptionBillContract.State(),
            onAction = {},
            onDismissRequest = {}
        )
    }
}

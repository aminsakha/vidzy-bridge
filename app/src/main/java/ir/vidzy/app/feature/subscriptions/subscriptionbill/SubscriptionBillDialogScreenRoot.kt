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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.toCurrency
import ir.vidzy.app.view.widget.Toaster

@Composable
fun SubscriptionBillDialogScreenRoot(
    data: SubscriptionBillModel,
    entityId: String? = null,
    redirectUrl: String? = null,
    voucher: String? = null,
    onDismissRequest: () -> Unit,
    onNavigateToSuccess: (SubscriptionPaymentReceiptModel) -> Unit,
    onNavigateToError: () -> Unit
) {
    val vm = hiltViewModel<SubscriptionBillViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onAction(SubscriptionBillContract.Action.SetBillData(data))
        onAction(SubscriptionBillContract.Action.SetInitialData(entityId, redirectUrl, voucher))
    }

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            is SubscriptionBillContract.Effect.ShowErrorMessage -> {
                Toaster.error(context, effect.message.asString(context))
            }
            is SubscriptionBillContract.Effect.ShowMessage -> {
                Toaster.message(context, effect.message.asString(context))
            }

            SubscriptionBillContract.Effect.ShowLogin -> { /* Navigate to Login */
            }

            is SubscriptionBillContract.Effect.NavigateToSuccess -> {
                onNavigateToSuccess(effect.receipt)
            }

            is SubscriptionBillContract.Effect.OpenBrowser -> {
                (context as? Activity)?.openUrlInBrowser(effect.url)
                onDismissRequest()
            }

            SubscriptionBillContract.Effect.NavigateToError -> onNavigateToError()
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
            onDismissRequest = { onAction(SubscriptionBillContract.Action.DismissMarketDialog) },
            onConfirmClick = {
                val url = when (BuildConfig.FLAVOR) {
                    "bazaar" -> "https://cafebazaar.ir/install"
                    "myket" -> "https://myket.ir/download"
                    else -> ""
                }
                if (url.isNotEmpty()) (context as? Activity)?.openUrlInBrowser(url)
                onAction(SubscriptionBillContract.Action.DismissMarketDialog)
            },
            onDeniedClick = { onAction(SubscriptionBillContract.Action.DismissMarketDialog) }
        )
    }
}

@Composable
private fun BillRow(label: String, value: String, isHighlighted: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = value,
            style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
            color = if (isHighlighted) VidzyTheme.colors.textBrand else VidzyTheme.colors.textOnSurface
        )
        Text(
            text = label, style = VidzyTheme.typography.titleSmall,
            color = if (isHighlighted) VidzyTheme.colors.textBrand else VidzyTheme.colors.textOnSurface
        )
    }
}

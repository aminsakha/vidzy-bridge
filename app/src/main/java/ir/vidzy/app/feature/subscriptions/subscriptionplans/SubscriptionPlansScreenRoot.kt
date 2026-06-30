package ir.vidzy.app.feature.subscriptions.subscriptionplans

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.components.input.VidzyInput
import ir.kidzyland.core.ui.components.input.VidzyInputState
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionbill.SubscriptionBillDialogScreenRoot
import ir.vidzy.app.feature.subscriptions.subscriptionbill.SubscriptionBillViewModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.component.SubscriptionHeader
import ir.vidzy.app.feature.subscriptions.subscriptionplans.component.SubscriptionPlanItem
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.delay

@Composable
fun SubscriptionPlansScreenRoot(
    vm: SubscriptionPlansViewModel,
    billVm: SubscriptionBillViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSuccess: () -> Unit
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onAction(SubscriptionPlansContract.Action.GetSubSubscriptionsList)
    }

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            is SubscriptionPlansContract.Effect.ShowErrorMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.error(context, text)
                }
            }

            is SubscriptionPlansContract.Effect.ShowMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.message(context, text)
                }
            }

            is SubscriptionPlansContract.Effect.NavigateBack -> onNavigateBack()
            is SubscriptionPlansContract.Effect.ShowLogin -> {}
            is SubscriptionPlansContract.Effect.NavigateToSuccess -> onNavigateToSuccess()
        }
    }

    SubscriptionPlansScreen(
        billVm = billVm,
        state = state,
        onAction = onAction
    )

}

@Composable
private fun SubscriptionPlansScreen(
    billVm: SubscriptionBillViewModel,
    state: SubscriptionPlansContract.State,
    onAction: (SubscriptionPlansContract.Action) -> Unit
) {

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
                color = VidzyTheme.colors.textOnPrimary,
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            state.plansList.forEachIndexed { index, plan ->
                var visible by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    delay(index * 80L)
                    visible = true
                }

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(
                        initialOffsetY = { -it / 3 }
                    )
                ) {
                    SubscriptionPlanItem(
                        data = plan,
                        onItemClick = {
                            onAction(SubscriptionPlansContract.Action.OnPlanCLicked(plan))
                        }
                    )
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
                buttonSpec = VidzyButtonSpec.Large,
                enabled = true,
            )
        }

        if (state.showBillDialog && state.bill != null) {
            SubscriptionBillDialogScreenRoot(
                vm = billVm,
                data = state.bill,
                onDismissRequest = { onAction(SubscriptionPlansContract.Action.DismissBillDialog) },
                onNavigateToSuccess = { onAction(SubscriptionPlansContract.Action.ShowPaymentSuccessScreen) }
            )
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Preview(name = "Subscription Plans Screen", showBackground = true, device = "id:Nexus S")
@Preview(name = "Subscription Plans Screen", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SubscriptionPlansScreenDefaultPreview() {
    ProvideVidzyTheme {
//        SubscriptionPlansScreen(
//            state = SubscriptionPlansContract.State(
//                isLoading = false,
//                plansList = listOf(
//                    SubscriptionPlanItemModel(
//                        id = 1L,
//                        name = "اشتراک ماهانه",
//                        price = 99000,
//                        isDiscountPrice = true,
//                        cafeBazarProductId = "monthly_plan_bazaar",
//                        myketProductId = "monthly_plan_myket",
//                        productId = 101L,
//                        afterDiscountPrice = 88000,
//                        taxRate = 10f
//                    ),
//                    SubscriptionPlanItemModel(
//                        id = 2L,
//                        name = "اشتراک سه ماهه",
//                        price = 249000,
//                        cafeBazarProductId = "quarterly_plan_bazaar",
//                        myketProductId = "quarterly_plan_myket",
//                        productId = 102L,
//                        afterDiscountPrice = 88000,
//                        taxRate = 10f
//                    ),
//                    SubscriptionPlanItemModel(
//                        id = 3L,
//                        name = "اشتراک سالانه",
//                        price = 799000,
//                        cafeBazarProductId = "yearly_plan_bazaar",
//                        myketProductId = "yearly_plan_myket",
//                        productId = 103L,
//                        afterDiscountPrice = 88000,
//                        taxRate = 10f
//                    ),
//                ).toImmutableList()
//            ),
//            onAction = {},
//        )
    }
}
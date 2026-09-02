package ir.vidzy.tv.subscription.planList

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onDataComposable
import ir.vidzy.tv.common.model.SubscriptionModel
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.subscription.component.HeaderSubscriptionShop
import ir.vidzy.tv.subscription.planList.component.AddVoucher
import ir.vidzy.tv.subscription.planList.component.SubscriptionList

@Composable
fun SubscriptionPlansListScreen() {
    val viewModel = hiltViewModel<SubscriptionPlansListViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigation = LocalNavigation.current
    val context = LocalContext.current
    val activityResultRegistry = LocalActivityResultRegistryOwner.current!!.activityResultRegistry
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.onLaunch() }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            SubscriptionPlansListViewModel.Event.NotLoggedIn -> {
                navigation.navigate(Screen.NeedLoginDialog.route)
            }

            SubscriptionPlansListViewModel.Event.NavigateToSubscriptionProfile -> {
                navigation.navigate(Screen.SubscriptionProfile.route) {
                    popUpTo(Screen.SubscriptionRoute.route) { inclusive = true }
                }
            }

            is SubscriptionPlansListViewModel.Event.Toast -> {
                toast.showToast(event.message)
            }
        }
    }

    SubscriptionShopScreenContent(
        state = state,
        onItemClick = { plan ->
            viewModel.apply {
                setSelectedPlan(plan)
                payThePrice(
                    false,
                    "",
                    context,
                    activityResultRegistry,
                    viewModel.getSelectedPlan()?.voucher,
                )
            }
        },
        onValueChange = viewModel::setVoucher,
        onAddVoucherClick = {
            if (BuildConfig.FLAVOR == viewModel.MYKET_VERSION)
                toast.showToast(
                    VidzyToastModel(
                        textRes = R.string.subscription_do_not_use_myket_market,
                        state = VidzyToastState.Error,
                    )
                )
            else viewModel.checkVoucher()
        },
        onPaymentUrl = { url ->
            val plan = viewModel.getSelectedPlan()!!
            if (plan.price > 0) {
                navigation.navigate(
                    Screen.SubscriptionQrCodeDialog.withArg(
                        url = url,
                        productName = plan.name,
                        price =
                            if (plan.discountPrice == 0) plan.formatBalanceBeforeDiscount()
                            else plan.formatBalanceAfterDiscount(),
                    )
                )
                viewModel.clearPaymentUrl()
            } else {
                toast.showToast(
                    VidzyToastModel(
                        textRes = R.string.subscription_plan_activated,
                        state = VidzyToastState.Default,
                    )
                )
            }
        },
    )
}

@Composable
fun SubscriptionShopScreenContent(
    state: SubscriptionPlansListViewModel.State,
    onItemClick: (SubscriptionModel) -> Unit,
    onValueChange: (String) -> Unit,
    onAddVoucherClick: () -> Unit,
    onPaymentUrl: @Composable (String) -> Unit,
) {
    MainBackground {
        state.subscriptionPlansState.onDataComposable {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HeaderSubscriptionShop()

                Spacer(modifier = Modifier.height(25.dp))

                SubscriptionList(
                    subscriptionPlans =
                        if (!state.voucherIsSet) state.subscriptionPlans
                        else state.subscriptionPlansAfterVoucher,
                    onItemClick = onItemClick,
                )

                Spacer(modifier = Modifier.height(25.dp))

                AddVoucher(
                    value = state.voucher,
                    onValueChange = onValueChange,
                    onAddVoucherClick = onAddVoucherClick,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.subscription_free_account_option_text),
                    style = VidzyTheme.typography.titleSmall,
                    color = VidzyTheme.colors.textOnPrimary,
                )

                Spacer(modifier = Modifier.padding(bottom = 22.dp))
            }
        }

        state.paymentUrl?.let { url -> onPaymentUrl(url) }

        if (state.isLoading) Loading()
    }
}

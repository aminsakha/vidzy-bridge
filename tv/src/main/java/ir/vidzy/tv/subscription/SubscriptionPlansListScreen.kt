package ir.vidzy.tv.subscription

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.AddVoucher
import ir.vidzy.tv.coreUi.component.HeaderSubscriptionShop
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.ext.onDataComposable
import ir.vidzy.tv.coreUi.model.SubscriptionModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Dimens
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.primaryColorPurple25
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.subscription.SubscriptionPlansListViewModel.Event
import kotlinx.collections.immutable.ImmutableList

@Composable
fun SubscriptionPlansListScreen() {
    val viewModel = hiltViewModel<SubscriptionPlansListViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val context = LocalContext.current
    val activityResultRegistry = LocalActivityResultRegistryOwner.current!!.activityResultRegistry
    val toast = LocalToast.current

    LaunchedEffect(Unit) {
        viewModel.onLaunch()
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            Event.NotLoggedIn -> {
                navigation.navigate(Screen.NeedLoginDialog.route)
            }

            Event.NavigateToSubscriptionProfile -> {
                navigation.navigate(Screen.SubscriptionProfile.route) {
                    popUpTo(Screen.SubscriptionRoute.route) {
                        inclusive = true
                    }
                }
            }

            is Event.Toast -> {
                toast.showToast(event.message)
            }
        }
    }

    SubscriptionShopScreenContent(
        state = state,
        onItemClick = { plan ->
            viewModel.apply {
                setSelectedPlan(plan)
                sendClickOnSubscriptionPlan(plan.name)

                payThePrice(
                    false,
                    "",
                    context,
                    activityResultRegistry,
                    viewModel.getSelectedPlan()?.voucher
                )
            }
        },
        onValueChange = viewModel::setVoucher,
        onAddVoucherClick = {
            if (BuildConfig.FLAVOR == viewModel.MYKET_VERSION)
                toast.showToast(
                    KidzyToastModel(
                        textRes = R.string.subscription_do_not_use_myket_market,
                        state = KidzyToastState.Error
                    )
                )
            else
                viewModel.checkVoucher()
        },
        onPaymentUrl = { url ->
            val plan = viewModel.getSelectedPlan()!!
            if (plan.price > 0) {
                navigation.navigate(
                    Screen.SubscriptionQrCodeDialog.withArg(
                        url = url,
                        productName = plan.name,
                        price = if (plan.discountPrice == 0) plan.formatBalanceBeforeDiscount()
                        else plan.formatBalanceAfterDiscount()
                    )
                )
                viewModel.clearPaymentUrl()
            } else {
                toast.showToast(
                    KidzyToastModel(
                        textRes = R.string.subscription_plan_activated,
                        state = KidzyToastState.Default
                    )
                )
            }
        }
    )
}

@Composable
fun SubscriptionShopScreenContent(
    state: SubscriptionPlansListViewModel.State,
    onItemClick: (SubscriptionModel) -> Unit,
    onValueChange: (String) -> Unit,
    onAddVoucherClick: () -> Unit,
    onPaymentUrl: @Composable (String) -> Unit
) {
    MainBackground {

        state.subscriptionPlansState.onDataComposable {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                HeaderSubscriptionShop()

                Spacer(
                    modifier = Modifier.height(25.dp)
                )

                SubscriptionList(
                    subscriptionPlans = if (!state.voucherIsSet)
                        state.subscriptionPlans
                    else
                        state.subscriptionPlansAfterVoucher,
                    onItemClick = onItemClick
                )

                Spacer(
                    modifier = Modifier.height(25.dp)
                )

                AddVoucher(
                    value = state.voucher,
                    onValueChange = onValueChange,
                    onAddVoucherClick = onAddVoucherClick
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = stringResource(R.string.subscription_free_account_option_text),
                    style = AppTextStyles.textWhite
                )

                Spacer(
                    modifier = Modifier.padding(bottom = 22.dp)
                )
            }
        }

        state.paymentUrl?.let { url ->
            onPaymentUrl(url)
        }

        (state.activeSubscriptionState.isLoading ||
                state.activeSubscriptionRequestState.isLoading ||
                state.checkVoucherState.isLoading ||
                state.validatePaymentState.isLoading ||
                state.lastActiveSubscriptionState.isLoading).Loading()
    }
}

@Composable
fun SubscriptionList(
    subscriptionPlans: ImmutableList<SubscriptionModel>,
    onItemClick: (plan: SubscriptionModel) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(R.string.subscription_product_list_unlimited_time_title_text),
            style = AppTextStyles.textWhiteLarge
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            items(subscriptionPlans.size) {
                SubscriptionListItem(subscriptionPlans[it]) { plane ->
                    onItemClick(plane)
                }
            }
        }

    }
}

@Composable
fun SubscriptionListItem(data: SubscriptionModel, onItemClick: (plan: SubscriptionModel) -> Unit) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    Column(
        modifier = Modifier
            .padding(horizontal = 10.dp)
            .padding(top = 20.dp)
            .width(180.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onItemClick(data)
            }
            .clip(RoundedCornerShape(Dimens.cornerRadiusButton))
            .background(primaryColorPurple25)
            .padding(horizontal = 10.dp)
            .padding(vertical = 15.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = data.name,
            style = AppTextStyles.textPurpleDarkBold
        )

        Text(
            text = data.formatBalanceBeforeDiscount(),
            style = AppTextStyles.textPurple.copy(
                textDecoration = if (data.discountPrice != 0) TextDecoration.LineThrough else TextDecoration.None
            ),
            modifier = Modifier.padding(top = 14.dp)
        )

        if (data.discountPrice != 0)
            Text(
                text = data.formatBalanceAfterDiscount(),
                style = AppTextStyles.textPurple,
                modifier = Modifier.padding(top = 8.dp)
            )

    }

}
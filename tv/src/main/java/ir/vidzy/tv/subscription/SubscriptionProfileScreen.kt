package ir.vidzy.tv.subscription

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.tv.coreUi.component.CountDownTimer
import ir.vidzy.tv.coreUi.component.HeaderSubscriptionShop
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.ext.onDataComposable
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.subscription.SubscriptionProfileViewModel.Event

@Composable
fun SubscriptionProfileScreen() {
    val viewModel = hiltViewModel<SubscriptionProfileViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) {
        viewModel.onLaunch()
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Event.Toast)
            toast.showToast(event.message)
    }

    SubscriptionProfileScreenContent(
        state = state,
        onBuySubscription = {
            navigation.navigate(Screen.SubscriptionPlansList.route)
        }
    )
}

@Composable
fun SubscriptionProfileScreenContent(
    state: SubscriptionProfileViewModel.State,
    onBuySubscription: () -> Unit
) {
    MainBackground {
        state.activeSubscriptionState.onDataComposable {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HeaderSubscriptionShop()

                Spacer(
                    modifier = Modifier.height(34.dp)
                )

                CountDownTimer(
                    isProfileScreen = false,
                    subsName = state.purchasedSubscriptionName,
                    timer = state.subscriptionTimeEnds,
                    onBuySubscription = onBuySubscription
                )
            }

        }
    }
}
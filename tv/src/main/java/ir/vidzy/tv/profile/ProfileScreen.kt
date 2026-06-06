package ir.vidzy.tv.profile

import androidx.compose.foundation.layout.Arrangement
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
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.CountDownTimer
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.dialogs.ConfirmationDialog
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.profile.ProfileViewModel.Event
import ir.vidzy.tv.profile.components.ProfileAboutVidzyList
import ir.vidzy.tv.profile.components.ProfileDetail
import ir.vidzy.tv.profile.components.ProfileFavoriteList

@Composable
fun ProfileScreen() {
    val viewModel = hiltViewModel<ProfileViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val toast = LocalToast.current
    val navigation = LocalNavigation.current

    LaunchedEffect(Unit) { viewModel.onLaunch() }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            Event.NotLoggedIn -> {
                navigation.navigate(Screen.NeedLoginDialog.route)
            }

            Event.UserLoggedOut -> {
                navigation.navigate(Screen.Splash.route) {
                    popUpTo(Screen.Profile.route) { inclusive = true }
                }
            }

            is Event.Toast -> {
                toast.showToast(event.message)
            }
        }
    }

    ProfileScreenContent(
        state = state,
        onBuySubscriptionClick = { navigation.navigate(Screen.SubscriptionPlansList.route) },
        onAboutVidzyClick = { id -> navigation.navigate(getRoute(id)) },
        onLogoutClick = viewModel::showLogoutDialog,
        onChildClick = viewModel::switchAuthorizedChild,
        onConfirmLogoutClick = viewModel::logout,
        onDismissLogoutDialog = viewModel::hideLogoutDialog,
        onFilmItemClick = { id -> navigation.navigate(Screen.MoviesDetail.withArg(id)) },
        onSerialItemClick = { id -> navigation.navigate(Screen.SerialDetail.withArg(id)) },
        onSeasonItemClick = { id -> navigation.navigate(Screen.SerialEpisodeDetail.withArg(id)) },
    )
}

@Composable
fun ProfileScreenContent(
    state: ProfileViewModel.State,
    onBuySubscriptionClick: () -> Unit,
    onAboutVidzyClick: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    onChildClick: (Long) -> Unit,
    onFilmItemClick: (Long) -> Unit,
    onSerialItemClick: (Long) -> Unit,
    onConfirmLogoutClick: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    onSeasonItemClick: (Long) -> Unit,
) {
    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            state.profileDetail?.let {
                ProfileDetail(
                    profileDetail = it,
                    userPhoneNumber = state.phoneNumber,
                    children = state.childrenList,
                    onItemClick = onChildClick,
                )

                Spacer(Modifier.height(16.dp))

                CountDownTimer(
                    isAuthorized = state.profileDetail.isAuthorized,
                    subsName = state.purchasedSubscriptionName,
                    timer = state.subscriptionTimeEnds,
                    onBuySubscription = onBuySubscriptionClick,
                )

                Spacer(Modifier.height(16.dp))

                ProfileAboutVidzyList(
                    onItemClick = onAboutVidzyClick,
                    onLogoutClick = onLogoutClick,
                )

                Spacer(Modifier.height(20.dp))

                ProfileFavoriteList(
                    data = state.favouritesVideos,
                    onFilmItemClick = onFilmItemClick,
                    onSerialItemClick = onSerialItemClick,
                    onSeasonItemClick = onSeasonItemClick,
                )
            }
        }

        (state.authorizedChildrenState.isLoading ||
                state.removeFavouritesState.isLoading ||
                state.switchAuthorizedChildState.isLoading)
            .Loading()

        ConfirmationDialog(
            showDialog = state.showLogoutDialog,
            description = R.string.dialog_logout_message,
            buttonAcceptText = R.string.button_confirm_text,
            buttonDeniedText = R.string.button_cancel_text,
            onConfirm = onConfirmLogoutClick,
            onDenied = onDismissLogoutDialog,
            onDismiss = onDismissLogoutDialog,
        )
    }
}

private fun getRoute(id: Int): String =
    when (id) {
        0 -> Screen.AboutUs.route
        1 -> Screen.Privacy.route
        else -> ""
    }

package ir.vidzy.tv.serialMovie.seasonDetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.tv.common.component.FilmDetail
import ir.vidzy.tv.common.component.HeaderBanner
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.dialogs.NoInternetDialog
import ir.vidzy.tv.common.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.serialMovie.seasonDetail.SerialSeasonDetailViewModel.Event
import ir.vidzy.tv.serialMovie.seasonDetail.component.OtherSeasonList

@Composable
fun SerialSeasonDetailScreen(serialId: Long) {
    val viewModel = hiltViewModel<SerialSeasonDetailViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.setSerialIdAndLoadSeasons(serialId) }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            Event.NotLoggedIn -> {
                navigation.navigate(Screen.NeedLoginDialog.route)
            }

            is Event.Toast -> {
                toast.showToast(event.message)
            }
        }
    }

    SerialSeasonDetailScreenComponent(
        state = state,
        onBackPress = { navigation.popBackStack() },
        onItemClick = { id -> navigation.navigate(Screen.SerialEpisodeDetail.withArg(id)) },
        onDismiss = viewModel::onLaunch,
        onRetry = viewModel::onLaunch,
    )
}

@Composable
fun SerialSeasonDetailScreenComponent(
    state: SerialSeasonDetailViewModel.State,
    onBackPress: () -> Unit,
    onItemClick: (Long) -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {

    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeaderBanner(
                banner = state.serial?.desktopCover,
                isBackPressVisible = true,
                onBackPress = onBackPress,
                onWhiteButtonClicked = {},
                onPurpleButtonClicked = {},
            )

            if (!state.isLoading) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 14.dp),
                    horizontalAlignment = AbsoluteAlignment.Right,
                    verticalArrangement = Arrangement.Top,
                ) {
                    state.detail?.let { detail ->
                        FilmDetail(
                            detail = detail,
                            modifier = Modifier.padding(start = 50.dp, end = 54.dp),
                            isDownloadButtonVisible = false,
                            isFavoriteButtonVisible = false,
                            onDownloadClick = {},
                            onFavoriteClick = {},
                        )
                    }

                    if (!state.isNoData) {
                        OtherSeasonList(seasons = state.seasons, onItemClick = onItemClick)
                    }
                }
            }
        }

        if (state.isLoading) Loading()

        if (state.isInternetError)
            NoInternetDialog(onDismiss = onDismiss, onDenied = onDismiss, onConfirm = onRetry)

        if (state.isServerError) ServerErrorDialog(onRetry = onRetry, onDismiss = onDismiss)
    }
}

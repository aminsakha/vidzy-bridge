package ir.vidzy.tv.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import ir.kidzyland.core.ui.components.search.VidzySearchBar
import ir.kidzyland.core.ui.components.search.VidzySearchBarSize
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.HeaderBannersSlider
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.dialogs.EmptyState
import ir.vidzy.tv.common.component.dialogs.NoInternetDialog
import ir.vidzy.tv.common.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.home.HomeViewModel.Event.Toast
import ir.vidzy.tv.home.component.HomeFilmList

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen() {
    val viewModel = hiltViewModel<HomeViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.onLaunch() }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Toast) toast.showToast(event.message)
    }

    HomeScreenContent(
        state = state,
        onSearchTextChange = viewModel::searchText,
        onSearchClick = { navigation.navigate(Screen.Search.withArg(state.searchText)) },
        onNavigate = { route -> navigation.navigate(route) },
        onErrorDismiss = viewModel::onLaunch,
        onRetryLoad = viewModel::onLaunch,
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreenContent(
    state: HomeViewModel.State,
    onSearchTextChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onNavigate: (String) -> Unit,
    onErrorDismiss: () -> Unit,
    onRetryLoad: () -> Unit,
) {
    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeaderBannersSlider(state.banners)

            VidzySearchBar(
                value = state.searchText,
                onValueChange = onSearchTextChange,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .tvFocusableScale(),
                searchModifier = Modifier.tvFocusableScale(1.2f),
                clearModifier = Modifier.tvFocusableScale(1.2f),
                micModifier = Modifier.tvFocusableScale(1.2f),
                placeholder = stringResource(R.string.search_bar_hint_text),
                showMic = false,
                size = VidzySearchBarSize.Medium,
                onSearchClick = onSearchClick,
                onClearClick = { onSearchTextChange("") },
            )

            state.videoList.data?.let {
                HomeFilmList(
                    videoList = it,
                    onItemGroupClick = onNavigate,
                    onItemFilmClick = { id -> onNavigate(Screen.MoviesDetail.withArg(id)) },
                    onItemSerialClick = { id -> onNavigate(Screen.SerialDetail.withArg(id)) },
                    onItemCharacterClick = { title ->
                        onNavigate(Screen.CharacterMoviesList.withArg(title))
                    },
                )
            }

            if (state.isNoData) EmptyState()
        }

        if (state.videosListState.isLoading) Loading()

        if (state.isInternetError)
            NoInternetDialog(
                onDismiss = onErrorDismiss,
                onDenied = onRetryLoad,
                onConfirm = onErrorDismiss,
            )

        if (state.isServerError)
            ServerErrorDialog(onRetry = onRetryLoad, onDismiss = onErrorDismiss)
    }
}

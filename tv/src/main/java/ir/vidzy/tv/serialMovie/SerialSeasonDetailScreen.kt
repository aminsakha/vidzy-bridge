package ir.vidzy.tv.serialMovie

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.FilmDetail
import ir.vidzy.tv.coreUi.component.HeaderBanner
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoDetailItemList
import ir.vidzy.tv.coreUi.component.dialogs.EmptyState
import ir.vidzy.tv.coreUi.component.dialogs.NoInternetDialog
import ir.vidzy.tv.coreUi.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.model.FilmDetailModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.serialMovie.SerialSeasonDetailViewModel.Event

@Composable
fun SerialSeasonDetailScreen(serialId: Long) {
    val viewModel = hiltViewModel<SerialSeasonDetailViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) {
        viewModel.setSerialIdAndLoadSeasons(serialId)
    }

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
        onItemClick = { id ->
            navigation.navigate(
                Screen.SerialEpisodeDetail.withArg(id)
            )
        },
        onDismiss = viewModel::onLaunch,
        onRetry = viewModel::onLaunch
    )
}

@Composable
fun SerialSeasonDetailScreenComponent(
    state: SerialSeasonDetailViewModel.State,
    onBackPress: () -> Unit,
    onItemClick: (Long) -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {

    MainBackground {

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HeaderBanner(
                banner = state.serial?.image,
                isBackPressVisible = true,
                onBackPress = onBackPress,
                onWhiteButtonClicked = {},
                onPurpleButtonClicked = {}
            )

            if (!state.isNoData)
                state.detail?.let {
                    SerialDetailAndSeasonList(
                        detail = it,
                        seasons = state.seasons,
                        onItemClick = onItemClick
                    )
                }

            state.isNoData.EmptyState()
        }

        state.seasonsState.isLoading.Loading()

        state.isInternetError.NoInternetDialog(
            onDismiss = onDismiss,
            onDenied = onDismiss,
            onConfirm = onRetry
        )

        state.isServerError.ServerErrorDialog(
            onRetry = onRetry,
            onDismiss = onDismiss
        )
    }

}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SerialDetailAndSeasonList(
    detail: FilmDetailModel,
    seasons: List<VideoItemModel>,
    onItemClick: (Long) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = AbsoluteAlignment.Right,
        verticalArrangement = Arrangement.Top
    ) {

        FilmDetail(
            detail = detail,
            modifier = Modifier.padding(start = 70.dp, end = 54.dp),
            isDownloadButtonVisible = false,
            isFavoriteButtonVisible = false,
            onDownloadClick = {},
            onFavoriteClick = {}
        )

        if (!seasons.isEmpty()) Text(
            text = stringResource(R.string.serial_detail_other_Season_text),
            style = AppTextStyles.textWhiteBold,
            modifier = Modifier.padding(top = 18.dp, start = 70.dp)
        )

        LazyRow(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp, top = 4.dp)
        ) {
            items(seasons.size) {
                VideoDetailItemList(
                    data = seasons[it],
                    index = it,
                    dataSize = seasons.size,
                    onFocusedItem = {},
                    onItemClick = onItemClick
                )
            }
        }
    }
}


package ir.vidzy.tv.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.HeaderBannersSlider
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.SearchBar
import ir.vidzy.tv.coreUi.component.VideoItemList
import ir.vidzy.tv.coreUi.component.dialogs.EmptyState
import ir.vidzy.tv.coreUi.component.dialogs.NoInternetDialog
import ir.vidzy.tv.coreUi.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.ext.fadingEdge
import ir.vidzy.tv.coreUi.model.HomeGroupModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.home.HomeViewModel.Event.Toast

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen() {
    val viewModel = hiltViewModel<HomeViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) {
        viewModel.onLaunch()
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Toast)
            toast.showToast(event.message)
    }

    HomeScreenContent(
        state = state,
        onSearchTextChange = viewModel::searchText,
        onSearchClick = {
            navigation.navigate(Screen.Search.withArg(state.searchText))
        },
        onNavigate = { route, tags ->
            navigation.apply {
                currentBackStackEntry?.savedStateHandle?.set(Screen.VIDEO_TAGS_KEY, tags)
                navigate(route)
            }
        },
        onErrorDismiss = viewModel::onLaunch,
        onRetryLoad = viewModel::onLaunch
    )

}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreenContent(
    state: HomeViewModel.State,
    onSearchTextChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onNavigate: (String, List<String>) -> Unit,
    onErrorDismiss: () -> Unit,
    onRetryLoad: () -> Unit
) {
    MainBackground {

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HeaderBannersSlider(state.banners)

            SearchBar(
                value = state.searchText,
                hint = stringResource(R.string.search_bar_hint_text),
                onChangeValue = onSearchTextChange,
                onSearchClicked = onSearchClick
            )

            Spacer(modifier = Modifier.height(6.dp))

            state.videoList.data?.let {
                HomeFilmList(
                    videoList = it,
                    onItemGroupClick = onNavigate,
                    onItemFilmClick = { id ->
                        onNavigate(Screen.MoviesDetail.withArg(id), emptyList())
                    },
                    onItemSerialClick = { id ->
                        onNavigate(Screen.SerialDetail.withArg(id), emptyList())
                    },
                    onItemCharacterClick = { title ->
                        onNavigate(Screen.CharacterMoviesList.withArg(title), emptyList())
                    }
                )
            }

            state.isNoData.EmptyState()
        }

        //State
        state.videosListState.isLoading.Loading()

        state.isInternetError.NoInternetDialog(
            onDismiss = onErrorDismiss,
            onDenied = onRetryLoad,
            onConfirm = onErrorDismiss
        )

        state.isServerError.ServerErrorDialog(
            onRetry = onRetryLoad,
            onDismiss = onErrorDismiss
        )

        state.hasPremiumService

    }
}

@Composable
fun HomeFilmList(
    videoList: List<HomeGroupModel>,
    onItemGroupClick: (String, List<String>) -> Unit,
    onItemFilmClick: (Long) -> Unit,
    onItemSerialClick: (Long) -> Unit,
    onItemCharacterClick: (String) -> Unit
) {

    val topFade = Brush.verticalGradient(0f to Color.Transparent, 0.03f to Primary500)

    LazyColumn(
        modifier = Modifier
            .padding(top = 4.dp)
            .fillMaxSize()
            .fadingEdge(topFade)
    ) {

        items(videoList.size) {
            if (videoList[it].type != HomeProductType.Banners)
                HomeFilmListItem(
                    data = videoList[it],
                    onItemGroupClick = onItemGroupClick,
                    onItemFilmClick = onItemFilmClick,
                    onItemSerialClick = onItemSerialClick,
                    onItemCharacterClick = onItemCharacterClick
                )
        }

    }

}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeFilmListItem(
    data: HomeGroupModel,
    onItemGroupClick: (String, List<String>) -> Unit,
    onItemFilmClick: (Long) -> Unit,
    onItemSerialClick: (Long) -> Unit,
    onItemCharacterClick: (String) -> Unit,
) {

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = AbsoluteAlignment.Right
    ) {


        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            if (!data.isCharacterGroup())
                Row(
                    modifier = Modifier
                        .align(alignment = Alignment.TopEnd)
                        .clickable {
                            onItemGroupClick(
                                handleItemGroupNavigationByType(data.type),
                                data.getTags()
                            )
                        }
                ) {

                    Text(
                        text = stringResource(R.string.home_more_item_text),
                        modifier = Modifier.padding(start = 8.dp),
                        style = AppTextStyles.textTitleWhite
                    )

                    Image(
                        painter = painterResource(R.drawable.ic_more_items),
                        contentDescription = null,
                        modifier = Modifier.padding(end = 24.dp)
                    )

                }

            Text(
                text = data.title,
                modifier = Modifier
                    .align(alignment = Alignment.TopStart)
                    .padding(start = 24.dp),
                style = AppTextStyles.textTitleWhite
            )
        }

        LazyRow(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .focusGroup(),
        ) {
            items(data.items.size) {
                VideoItemList(
                    data = data.items[it],
                    index = it,
                    dataSize = data.items.size,
                    onFocusedItem = {},
                    onItemClick = { id, type, title ->
                        when (type) {
                            ProductType.Serial -> onItemSerialClick(id)
                            ProductType.Character -> onItemCharacterClick(title)
                            else -> onItemFilmClick(id)
                        }
                    }
                )
            }
        }
    }
}

private fun handleItemGroupNavigationByType(type: HomeProductType): String = when (type) {
    HomeProductType.Films -> Screen.Movie.route
    HomeProductType.Serials -> Screen.SerialMovie.route
    else -> Screen.MoviesListByTag.route
}

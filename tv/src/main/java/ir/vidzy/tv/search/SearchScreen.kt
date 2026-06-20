package ir.vidzy.tv.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.search.VidzySearchBar
import ir.kidzyland.core.ui.components.search.VidzySearchBarSize
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.search.SearchViewModel.Event
import ir.vidzy.tv.search.component.SearchFilmList

@Composable
fun SearchScreen(searchText: String?) {
    val viewModel = hiltViewModel<SearchViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(searchText) {
        searchText?.let { if (it != "{SEARCH_TEXT_ARG}") viewModel.searchTextHomeRoute(searchText) }
            ?: run { navigation.popBackStack() }
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Event.Toast) toast.showToast(event.message)
    }

    SearchScreenContent(
        state = state,
        onChangeValue = viewModel::searchText,
        onSearchClick = viewModel::searchTheWord,
        onItemClick = { id, type ->
            if (type == ProductType.Serial) navigation.navigate(Screen.SerialDetail.withArg(id))
            else navigation.navigate(Screen.MoviesDetail.withArg(id))
        },
    )
}

@Composable
fun SearchScreenContent(
    state: SearchViewModel.State,
    onChangeValue: (String) -> Unit,
    onSearchClick: () -> Unit,
    onItemClick: (Long, ProductType) -> Unit,
) {
    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            VidzySearchBar(
                value = state.searchText,
                onValueChange = onChangeValue,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .tvFocusableScale(),
                searchModifier = Modifier.tvFocusableScale(1.2f),
                clearModifier = Modifier.tvFocusableScale(1.2f),
                placeholder = stringResource(R.string.search_bar_hint_text),
                showMic = false,
                size = VidzySearchBarSize.Medium,
                onSearchClick = onSearchClick,
                onClearClick = { onChangeValue("") },
            )

            SearchFilmList(data = state.videoList, onItemClick = onItemClick)
        }
    }
}

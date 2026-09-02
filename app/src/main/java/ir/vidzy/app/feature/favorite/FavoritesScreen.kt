package ir.vidzy.app.feature.favorite

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.appbar.VidzyAppBar
import ir.kidzyland.core.ui.components.dialog.LoginDialog
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.favorite.component.FavoriteEmptyList
import ir.vidzy.app.feature.favorite.component.FavoritesItem
import ir.vidzy.app.feature.movies.SingleMoviesActivity
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.app.view.activity.LoginActivity
import ir.vidzy.app.view.widget.Toaster

@Composable
fun FavoritesListScreenRoot(
    onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<FavoritesListViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            is FavoritesListContract.Effect.ShowMessage ->
                Toaster.error(context, effect.message.asString(context))

            is FavoritesListContract.Effect.NavigateSingleVideo ->
                SingleMoviesActivity.showVideo(
                    context,
                    videoId = effect.entityId,
                    source = SourceScreens.FAVORITE
                )

            FavoritesListContract.Effect.NavigateToLogin -> context.startActivity(
                Intent(
                    context,
                    LoginActivity::class.java
                )
            )

            FavoritesListContract.Effect.NavigateToBack -> onNavigateBack()
        }
    }

    FavoritesScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun FavoritesScreen(
    state: FavoritesListContract.State,
    onAction: (FavoritesListContract.Action) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VidzyTheme.colors.surfaceBackground)
    ) {

        Image(
            painter = painterResource(R.mipmap.bg_background_page_shadow),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(vertical = 6.dp)
        ) {

            VidzyAppBar(
                title = stringResource(R.string.activity_favourites_title),
                onBackClick = { onAction(FavoritesListContract.Action.OnBackClicked) }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(vertical = 32.dp)
            ) {
                items(state.favouritesList.size) {
                    FavoritesItem(
                        title = state.favouritesList[it].title,
                        image = createImageUrl(state.favouritesList[it].image),
                        onItemClick = {
                            onAction(
                                FavoritesListContract.Action.ItemClicked(
                                    video = state.favouritesList[it]
                                )
                            )
                        },
                        onRemoveClick = {
                            onAction(
                                FavoritesListContract.Action.RemoveFromFavourites(
                                    entityId = state.favouritesList[it].entityId,
                                    postId = state.favouritesList[it].postId
                                )
                            )
                        }
                    )
                }
            }
        }

        if (state.showLoginDialog) {
            LoginDialog(
                onLoginClick = { onAction(FavoritesListContract.Action.OnLoginClicked) },
                onDismissRequest = { onAction(FavoritesListContract.Action.DismissLoginDialog) }
            )
        }

        if (state.isEmptyList) {
            FavoriteEmptyList(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.Center)
            )
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Preview
@Composable
private fun FavoritesScreenPreview() {
    ProvideVidzyTheme {
        FavoritesScreen(
            FavoritesListContract.State()
        ) { }
    }
}

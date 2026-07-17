package ir.vidzy.app.feature.seasonlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.view.widget.Toaster

@Composable
fun SeasonListScreenRoot(
    serialId: Long,
    onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<SeasonListViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onAction(SeasonListContract.Action.OnLaunch(serialId))
    }

    CollectSideEffect(vm.sideEffect) { effect ->
        when (effect) {
            is SeasonListContract.Effect.ShowError -> Toaster.error(
                context,
                effect.message.asString(context)
            )

            SeasonListContract.Effect.NavigateToLogin -> onNavigateBack()
        }
    }

    SeasonListScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun SeasonListScreen(
    state: SeasonListContract.State,
    onAction: (SeasonListContract.Action) -> Unit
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
                .conditional(state.isLoading) { blur(8.dp) }
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(vertical = 6.dp)
        ) {

        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }

    }
}

@Preview(device = "id:pixel_9")
@Composable
private fun SeasonListScreenPreview() {
    ProvideVidzyTheme {
        SeasonListScreen(
            state = SeasonListContract.State(),
            onAction = {}
        )
    }
}


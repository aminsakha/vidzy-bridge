package ir.vidzy.app.feature.challenge.list

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.feature.challenge.list.component.*
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.domain.model.ChallengeDisplayType

@Composable
fun ChallengeListScreenRoot(
    onNavigateToChallenge: (ChallengeUiModel) -> Unit,
) {
    val viewModel = hiltViewModel<ChallengeListViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onAction(ChallengeListContract.Action.ScreenResumed)
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is ChallengeListContract.Effect.NavigateToChallenge -> onNavigateToChallenge(effect.challenge)
        }
    }

    ChallengeListScreen(state = state, onAction = onAction)
}

@Composable
private fun ChallengeListScreen(
    state: ChallengeListContract.State,
    onAction: (ChallengeListContract.Action) -> Unit,
) {
    val listState = rememberLazyListState()
    val bannerScrollOffset by
    remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat().coerceAtMost(500f)
            } else {
                500f
            }
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.surfaceBackground)

    ) {
        Box(
            modifier =
                Modifier
                    .size(528.dp)
                    .align(Alignment.BottomCenter)
                    .blur(60.dp)
                    .offset(y = 264.dp)
                    .background(
                        color = VidzyTheme.colors.backgroundBrand,
                        shape = CircleShape,
                    )
        )
        Crossfade(
            targetState = state.screenState,
            label = "ChallengeListContentState",
        ) { screenState ->
            when (screenState) {
                ChallengeListContract.ScreenState.Loading -> VidzyLoadingOverlay()

                ChallengeListContract.ScreenState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ChallengeErrorList(
                            modifier = Modifier
                                .offset(y = 4.dp),
                            onRetryClick = { onAction(ChallengeListContract.Action.RetryClicked) },
                        )
                    }
                }


                ChallengeListContract.ScreenState.Empty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ChallengeEmptyList()
                    }
                }


                ChallengeListContract.ScreenState.Success -> {
                    LazyColumn(
                        state = listState,
                    ) {
                        item {
                            ChallengeBanner(
                                banner = state.banner,
                                modifier =
                                    Modifier.graphicsLayer {
                                        translationY = -bannerScrollOffset * 0.5f
                                        alpha = 1f - bannerScrollOffset / 500f
                                    },
                            )
                        }
                        items(state.challenges.size) { index ->
                            val challenge = state.challenges[index]
                            ChallengeListItem(
                                challenge = challenge,
                                onClick = { onAction(ChallengeListContract.Action.ChallengeClicked(challenge)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Challenge List")
@Composable
private fun ChallengeListScreenPreview() {
    ProvideVidzyTheme {
        ChallengeListScreen(
            state =
                ChallengeListContract.State(
                    screenState = ChallengeListContract.ScreenState.Success,
                    challenges =
                        listOf(
                            ChallengeUiModel(
                                entityId = 1,
                                name = "چالش ویدزی",
                                termsAndConditions = null,
                                targetProducts = emptyList(),
                                fromDateTime = 0,
                                toDateTime = 0,
                                winnersPageUrl = null,
                                backgroundImage = null,
                                winnersAnnouncementDateTime = 0,
                                expired = true,
                                prize = null,
                                displayType = ChallengeDisplayType.CLASSIC,
                            )
                        )
                ),
            onAction = {},
        )
    }
}

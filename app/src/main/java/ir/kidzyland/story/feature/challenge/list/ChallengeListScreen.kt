package ir.kidzyland.story.feature.challenge.list

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.FeatureUnavailableDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.list.component.ChallengeListContent
import ir.kidzyland.story.feature.challenge.list.component.ChallengeListLoading
import kotlinx.coroutines.flow.flowOf

@Composable
fun ChallengeListScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToChallenge: (Long) -> Unit,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChallengeListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val challenges = viewModel.challenges.collectAsLazyPagingItems()
    val toastHost = LocalParandeToastHost.current
    val refresh = challenges.loadState.refresh
    LaunchedEffect(refresh) {
        if (refresh is LoadState.Error && challenges.itemCount > 0) {
            toastHost.show(
                UiText.StringResource(R.string.challenge_list_refresh_error),
                type = ParandeTopToastType.Error,
            )
        }
    }
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            ChallengeListContract.Effect.NavigateBack -> onNavigateBack()
            is ChallengeListContract.Effect.NavigateToChallenge -> onNavigateToChallenge(effect.challengeId)
            is ChallengeListContract.Effect.OpenBannerLink ->
                onOpenLink(effect.link)
        }
    }
    if (state.isFeatureEnabled == false) {
        FeatureUnavailableDialog(onBack = onNavigateBack)
    } else {
        ChallengeListScreen(
            challenges = challenges,
            state = state,
            onRefresh = {
                if (challenges.loadState.refresh !is LoadState.Loading) {
                    challenges.refresh()
                }
            },
            onRetry = challenges::retry,
            onAction = viewModel::onAction,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChallengeListScreen(
    challenges: LazyPagingItems<Challenge>,
    state: ChallengeListContract.State,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onAction: (ChallengeListContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = challenges.loadState.refresh
    val isRefreshing = refresh is LoadState.Loading && challenges.itemCount > 0
    val contentState = when {
        state.isFeatureEnabled == null -> ChallengeListContract.ContentState.Loading
        challenges.itemCount > 0 -> ChallengeListContract.ContentState.Content
        refresh is LoadState.Error -> ChallengeListContract.ContentState.Error
        refresh is LoadState.Loading || !challenges.loadState.append.endOfPaginationReached -> ChallengeListContract.ContentState.Loading
        else -> ChallengeListContract.ContentState.Content
    }
    val pullState = rememberPullToRefreshState()
    Column(modifier
        .fillMaxSize()
        .background(ParandeTheme.colors.surfaceDim)) {
        ParandeTopBar(
            isLoading = contentState == ChallengeListContract.ContentState.Loading,
            title = stringResource(R.string.challenge_list_title),
            actionOneIcon = R.drawable.ic_login_back,
            onActionOneClick = rememberParandeClickAfterPress({ onAction(ChallengeListContract.Action.BackClicked) }),
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp),
        )
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.weight(1f),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                    containerColor = ParandeTheme.colors.primaryContainer,
                    color = ParandeTheme.colors.brandPrimary,
                )
            },
        ) {
            Crossfade(
                contentState,
                modifier = Modifier.fillMaxSize(),
                label = "ChallengeListState"
            ) { content ->
                when (content) {
                    ChallengeListContract.ContentState.Loading -> ChallengeListLoading(Modifier.fillMaxSize())
                    ChallengeListContract.ContentState.Error -> ParandeFullScreenError(onRetryClick = onRetry)
                    ChallengeListContract.ContentState.Content -> ChallengeListContent(
                        challenges = challenges,
                        banner = state.banner,
                        onRetry = onRetry,
                        onChallengeClick = { onAction(ChallengeListContract.Action.ChallengeClicked(it)) },
                        onBannerLinkClick = { onAction(ChallengeListContract.Action.BannerClicked(it)) },
                    )
                }
            }
        }
    }
}

@Preview(name = "مسابقه‌ها", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun ChallengeListPreview(
    @PreviewParameter(ChallengeListPreviewProvider::class) scenario: ChallengeListPreviewScenario,
) {
    val challenges = remember(scenario) {
        flowOf(
            PagingData.from(
                data = scenario.challenges,
                sourceLoadStates = LoadStates(
                    refresh = scenario.refresh,
                    prepend = LoadState.NotLoading(true),
                    append = scenario.append,
                ),
            )
        )
    }.collectAsLazyPagingItems()
    ProvideParandeTheme {
        ChallengeListScreen(challenges, ChallengeListContract.State(), {}, {}, {})
    }
}

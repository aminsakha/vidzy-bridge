package ir.kidzyland.story.feature.challenge.detail

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.FeatureUnavailableDialog
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.dialog.ParandeLoginRequiredDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.detail.component.ChallengeCelebration
import ir.kidzyland.story.feature.challenge.detail.component.ChallengeDetailContent

@Composable
fun ChallengeDetailScreenRoot(
    challengeId: Long,
    participationConfirmed: Boolean,
    onParticipationConsumed: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    onNavigateToQuestions: (Long, String) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChallengeDetailViewModel = hiltViewModel<ChallengeDetailViewModel, ChallengeDetailViewModel.Factory>(
        creationCallback = { it.create(challengeId) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isFeatureEnabled = state.isFeatureEnabled ?: return
    if (!isFeatureEnabled) {
        FeatureUnavailableDialog(onBack = onNavigateBack)
        return
    }
    LaunchedEffect(participationConfirmed, state.isLoading, state.detail != null) {
        if (participationConfirmed && !state.isLoading && state.detail != null) {
            viewModel.onAction(ChallengeDetailContract.Action.ParticipationConfirmed)
            onParticipationConsumed()
        }
    }
    val uriHandler = LocalUriHandler.current
    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
        when (effect) {
            ChallengeDetailContract.Effect.NavigateBack -> onNavigateBack()
            ChallengeDetailContract.Effect.NavigateToLogin -> onNavigateToLogin()
            is ChallengeDetailContract.Effect.NavigateToQuestions -> onNavigateToQuestions(effect.challengeId, effect.challengeTitle)
            is ChallengeDetailContract.Effect.NavigateToPlayer -> onNavigateToPlayer(effect.storyId)
            is ChallengeDetailContract.Effect.OpenWinners -> runCatching { uriHandler.openUri(effect.url) }
        }
    }
    ChallengeDetailScreen(state, viewModel::onAction, modifier)
}

@Composable
private fun ChallengeDetailScreen(
    state: ChallengeDetailContract.State,
    onAction: (ChallengeDetailContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()
    BoxWithConstraints(modifier.fillMaxSize().background(ParandeTheme.colors.surfaceDim)) {
        val viewportHeight = maxHeight
        Crossfade(
            targetState = state.isLoading to (state.errorMessage != null),
            modifier = Modifier.fillMaxSize(),
            label = "ChallengeDetailState",
        ) { (isLoading, hasError) ->
            Column(
                Modifier.fillMaxSize().condition(!isLoading && !hasError) {
                    verticalScroll(scrollState).heightIn(min = viewportHeight)
                },
            ) {
                ParandeTopBar(
                    isLoading = isLoading,
                    title = state.detail?.title ?: stringResource(R.string.challenge_detail_title),
                    actionOneIcon = R.drawable.ic_login_back,
                    onActionOneClick = rememberParandeClickAfterPress({ onAction(ChallengeDetailContract.Action.BackClicked) }),
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
                )
                when {
                    isLoading -> Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                        ParandeLoadingIndicator(Modifier.size(48.dp), showContainer = true)
                    }
                    hasError -> ParandeFullScreenError(
                        onRetryClick = { onAction(ChallengeDetailContract.Action.RetryClicked) },
                        modifier = Modifier.weight(1f),
                        description = state.errorMessage ?: UiText.StringResource(ir.kidzyland.core.ui.R.string.full_screen_error_description),
                    )
                    else -> state.detail?.let { detail ->
                        ChallengeCelebration {
                            Column(Modifier.heightIn(min = (viewportHeight - 72.dp).coerceAtLeast(0.dp))) {
                                ChallengeDetailContent(detail, onAction)
                            }
                        }
                    }
                }
            }
        }
    }
    when (state.dialog) {
        ChallengeDetailContract.Dialog.LoginRequired -> ParandeLoginRequiredDialog(
            onLoginClick = { onAction(ChallengeDetailContract.Action.LoginClicked) },
            onDismissRequest = { onAction(ChallengeDetailContract.Action.DialogDismissed) },
        )
        ChallengeDetailContract.Dialog.ChildRequired -> ParandeConfirmationDialog(
            message = stringResource(R.string.challenge_questions_child_required),
            confirmText = stringResource(R.string.challenge_questions_understood),
            onConfirm = {
                onAction(ChallengeDetailContract.Action.DialogDismissed)
                runCatching { uriHandler.openUri("https://zypod.ir/") }
            },
            onDismissRequest = { onAction(ChallengeDetailContract.Action.DialogDismissed) },
        )
        null -> Unit
    }
}

@Preview(name = "جزئیات مسابقه", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun ChallengeDetailPreview(
    @PreviewParameter(ChallengeDetailPreviewProvider::class) scenario: ChallengeDetailPreviewScenario,
) {
    ProvideParandeTheme {
        ChallengeDetailScreen(scenario.state, {})
    }
}

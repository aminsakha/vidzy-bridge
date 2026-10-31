package ir.kidzyland.story.feature.challenge.questions

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.component.ChallengeQuestionContent
import ir.kidzyland.story.feature.challenge.questions.component.ChallengeQuestionsMessage

@Composable
fun ChallengeQuestionsScreenRoot(
    challengeId: Long,
    challengeTitle: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChallengeQuestionsViewModel = hiltViewModel<ChallengeQuestionsViewModel, ChallengeQuestionsViewModel.Factory>(
        creationCallback = { it.create(challengeId, challengeTitle) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
        when (effect) {
            ChallengeQuestionsContract.Effect.NavigateBack -> onNavigateBack()
        }
    }
    BackHandler { viewModel.onAction(ChallengeQuestionsContract.Action.BackClicked) }
    ChallengeQuestionsScreen(state, viewModel::onAction, modifier)
}

@Composable
internal fun ChallengeQuestionsScreen(
    state: ChallengeQuestionsContract.State,
    onAction: (ChallengeQuestionsContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(ParandeTheme.colors.surfaceDim).imePadding()) {
        ParandeTopBar(
            isLoading = state.isQuestionsLoading,
            title = state.title.ifBlank { stringResource(R.string.challenge_questions_title) },
            actionOneIcon = R.drawable.ic_login_back,
            onActionOneClick = rememberParandeClickAfterPress({ onAction(ChallengeQuestionsContract.Action.BackClicked) }),
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
        )
        Crossfade(
            targetState = state.isQuestionsLoading to state.errorMessage,
            modifier = Modifier.weight(1f),
            label = "ChallengeQuestionsState",
        ) { (isLoading, errorMessage) ->
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ParandeLoadingIndicator(Modifier.size(48.dp), showContainer = true)
                }
                errorMessage != null -> ParandeFullScreenError(
                    onRetryClick = { onAction(ChallengeQuestionsContract.Action.RetryClicked) },
                    description = errorMessage,
                )
                state.unavailableMessage != null -> ChallengeQuestionsMessage(
                    message = state.unavailableMessage.asString(),
                    onBackClick = { onAction(ChallengeQuestionsContract.Action.BackClicked) },
                )
                state.questions.isEmpty() -> ChallengeQuestionsMessage(
                    message = stringResource(R.string.challenge_questions_empty),
                    onBackClick = { onAction(ChallengeQuestionsContract.Action.BackClicked) },
                    onRetryClick = { onAction(ChallengeQuestionsContract.Action.RetryClicked) },
                )
                else -> ChallengeQuestionContent(state, onAction)
            }
        }
    }
    if (state.showExitConfirmation) {
        ParandeConfirmationDialog(
            title = stringResource(R.string.challenge_questions_exit_title),
            message = stringResource(R.string.challenge_questions_exit_description),
            confirmText = stringResource(R.string.challenge_questions_exit),
            dismissText = stringResource(R.string.challenge_questions_stay),
            onConfirm = rememberParandeClickAfterPress({ onAction(ChallengeQuestionsContract.Action.ExitConfirmed) }),
            onDismissRequest = { onAction(ChallengeQuestionsContract.Action.ExitDismissed) },
            modifier = Modifier.heightIn(min = 224.dp),
        )
    }
}

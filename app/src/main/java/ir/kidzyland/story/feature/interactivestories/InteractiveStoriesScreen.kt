package ir.kidzyland.story.feature.interactivestories

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.AuthorizedChildRequiredDialog
import ir.kidzyland.core.ui.components.dialog.FeatureUnavailableDialog
import ir.kidzyland.core.ui.components.dialog.ParandeLoginRequiredDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.interactivestories.component.InteractiveStoriesList

@Composable
fun InteractiveStoriesScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToStory: (Long, String, String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InteractiveStoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            InteractiveStoriesContract.Effect.NavigateBack -> onNavigateBack()
            InteractiveStoriesContract.Effect.NavigateToLogin -> onNavigateToLogin()
            is InteractiveStoriesContract.Effect.NavigateToStory ->
                onNavigateToStory(effect.entityId, effect.url, effect.title)
            is InteractiveStoriesContract.Effect.ShowMessage -> toastHost.show(effect.message, type = ParandeTopToastType.Error)
            is InteractiveStoriesContract.Effect.OpenBannerLink ->
                onOpenLink(effect.link)
        }
    }
    if (state.isFeatureEnabled == false) {
        FeatureUnavailableDialog(onBack = onNavigateBack)
    } else {
        InteractiveStoriesScreen(state, viewModel::onAction, modifier)
    }
}

@Composable
private fun InteractiveStoriesScreen(
    state: InteractiveStoriesContract.State,
    onAction: (InteractiveStoriesContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state.isFeatureEnabled == null || state.isLoading
    Column(modifier.fillMaxSize().background(ParandeTheme.colors.surfaceDim)) {
        ParandeTopBar(
            isLoading = isLoading,
            title = stringResource(R.string.interactive_stories_title),
            actionOneIcon = R.drawable.ic_login_back,
            onActionOneClick = rememberParandeClickAfterPress({ onAction(InteractiveStoriesContract.Action.BackClicked) }),
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
        )
        Crossfade(
            targetState = isLoading to state.errorMessage,
            modifier = Modifier.weight(1f),
            label = "InteractiveStoriesState",
        ) { (isLoading, errorMessage) ->
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ParandeLoadingIndicator(modifier = Modifier.size(48.dp), showContainer = true)
                }
                errorMessage != null -> ParandeFullScreenError(
                    onRetryClick = { onAction(InteractiveStoriesContract.Action.RetryClicked) },
                    description = errorMessage,
                )
                else -> InteractiveStoriesList(
                    stories = state.stories,
                    banner = state.banner,
                    onBannerLinkClick = { onAction(InteractiveStoriesContract.Action.BannerClicked(it)) },
                    onStoryClick = { onAction(InteractiveStoriesContract.Action.StoryClicked(it)) },
                )
            }
        }
    }
    when (state.dialog) {
        InteractiveStoriesContract.Dialog.LoginRequired -> ParandeLoginRequiredDialog(
            onLoginClick = { onAction(InteractiveStoriesContract.Action.LoginClicked) },
            onDismissRequest = { onAction(InteractiveStoriesContract.Action.DialogDismissed) },
        )
        InteractiveStoriesContract.Dialog.ChildRequired -> AuthorizedChildRequiredDialog(
            onDismissRequest = { onAction(InteractiveStoriesContract.Action.DialogDismissed) },
        )
        null -> Unit
    }
}

@Preview(name = "داستان‌های تعاملی", widthDp = 360, heightDp = 760)
@Composable
private fun InteractiveStoriesPreview(
    @PreviewParameter(InteractiveStoriesPreviewProvider::class) scenario: InteractiveStoriesPreviewScenario,
) {
    ProvideParandeTheme {
        InteractiveStoriesScreen(state = scenario.state, onAction = {})
    }
}

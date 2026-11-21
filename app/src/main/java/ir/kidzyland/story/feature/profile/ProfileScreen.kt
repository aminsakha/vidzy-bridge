package ir.kidzyland.story.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.profile.ProfileContract.Action
import ir.kidzyland.story.feature.profile.ProfileContract.Effect
import ir.kidzyland.story.feature.profile.ProfileContract.State
import ir.kidzyland.story.feature.profile.component.GuestProfileCard
import ir.kidzyland.story.feature.profile.component.ProfileContent
import ir.kidzyland.story.feature.profile.component.ProfileDialogs
import ir.kidzyland.story.feature.profile.component.ProfileHeader
import ir.kidzyland.story.feature.profile.component.ProfileMenu

@Composable
fun ProfileScreenRoot(
    onNavigateToLogin: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToPlayer: (Long, Long?) -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(Action.ReturnedToProfile)
    }
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateToGuestHome -> onLoggedOut()
            Effect.NavigateToLogin -> onNavigateToLogin()
            Effect.NavigateToDownloads -> onNavigateToDownloads()
            Effect.NavigateToFavorites -> onNavigateToFavorites()
            is Effect.NavigateToPlayer -> onNavigateToPlayer(effect.id, effect.startPositionMs)
            is Effect.ShowError -> toastHost.show(effect.message, ParandeTopToastType.Error)
        }
    }
    ProfileScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
        onNavigateToAboutUs = onNavigateToAboutUs,
        onNavigateToPrivacyPolicy = onNavigateToPrivacyPolicy,
    )
}

@Composable
private fun ProfileScreen(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToAboutUs: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
) {
    val horizontalInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    BoxWithConstraints(modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)) {
        when {
            state.isGuest -> Box(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 88.dp),
                contentAlignment = Alignment.Center,
            ) {
                GuestProfileCard(onLoginClick = { onAction(Action.LoginClicked) })
            }
            state.profileError -> ParandeFullScreenError(
                onRetryClick = { onAction(Action.RetryProfile) },
                modifier = Modifier.windowInsetsPadding(horizontalInsets),
            )
            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                ProfileHeader(state, onAction)
                if (state.user != null) {
                    Column(
                        Modifier.fillMaxWidth()
                            .windowInsetsPadding(horizontalInsets)
                            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 88.dp),
                    ) {
                        ProfileContent(state, onAction)
                    }
                }
            }
        }
        if (!state.profileError) {
            ProfileMenu(
                onAboutUs = onNavigateToAboutUs,
                onPrivacyPolicy = onNavigateToPrivacyPolicy,
                onLogout = if (state.isGuest) null else { { onAction(Action.LogoutClicked) } },
                accountActionInProgress = state.accountActionInProgress,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
        ProfileDialogs(state, onAction)
    }
}

@Preview(widthDp = 360, heightDp = 760, locale = "fa")
@Composable
private fun ProfileScreenPreview(
    @PreviewParameter(ProfilePreviewProvider::class) scenario: ProfilePreviewScenario,
) {
    ProvideParandeTheme {
        ProfileScreen(state = scenario.state, onAction = {})
    }
}

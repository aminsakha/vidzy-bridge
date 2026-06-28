package ir.vidzy.app.feature.profile.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileContract.Effect
import ir.vidzy.app.feature.profile.ui.ProfileContract.FavouritesState
import ir.vidzy.app.feature.profile.ui.ProfileContract.PageState
import ir.vidzy.app.feature.profile.ui.ProfileContract.State
import ir.vidzy.app.feature.profile.ui.ProfileContract.SubscriptionState
import ir.vidzy.app.feature.profile.ui.component.*
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.domain.model.*

@Composable
fun ProfileScreenRoot(
    viewModel: ProfileViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToFavourites: () -> Unit,
    onNavigateToVideo: (Video) -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onRestartApp: () -> Unit,
    onUserSwitched: () -> Unit,
    onShowMoreOptionsDialog: () -> Unit,
    onShowLogoutDialog: () -> Unit,
    onShowRemoveFavouriteDialog: (Video) -> Unit,
    onShowSwitchChildDialog: (UserUiModel) -> Unit,
    onInitializeMusic: (Boolean) -> Unit,
    onSetMusicMuted: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateToLogin -> onNavigateToLogin()
            Effect.NavigateToSubscription -> onNavigateToSubscription()
            Effect.NavigateToFavourites -> onNavigateToFavourites()
            Effect.NavigateToAbout -> onNavigateToAbout()
            Effect.NavigateToPrivacy -> onNavigateToPrivacy()
            Effect.RestartApp -> onRestartApp()
            Effect.NotifyUserSwitched -> onUserSwitched()
            Effect.ShowMoreOptionsDialog -> onShowMoreOptionsDialog()
            Effect.ShowLogoutDialog -> onShowLogoutDialog()
            is Effect.NavigateToVideo -> onNavigateToVideo(effect.video)
            is Effect.ShowRemoveFavouriteDialog -> onShowRemoveFavouriteDialog(effect.video)
            is Effect.ShowSwitchChildDialog -> onShowSwitchChildDialog(effect.child)
            is Effect.InitializeMusic -> onInitializeMusic(effect.isMuted)
            is Effect.SetMusicMuted -> onSetMusicMuted(effect.isMuted)
            is Effect.ShowError -> Toaster.error(context, effect.message.asString(context))
            is Effect.ShowMessage -> Toaster.message(context, effect.message.asString(context))
        }
    }

    ProfileScreen(state = uiState, onAction = onAction)
}

@Composable
private fun ProfileScreen(
    state: State,
    onAction: (Action) -> Unit,
) {
    val isLoading = state.pageState == PageState.Loading || state.isBlockingLoading

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.surfaceBackground)
    ) {
        ProfileBackgroundDecoration()

        when (state.pageState) {
            PageState.Loading -> Unit
            PageState.NotLoggedIn -> MustLoginContent(onAction = onAction)
            PageState.ChildLoggedIn,
            PageState.ParentLoggedIn -> {
                LoggedInContent(
                    state = state,
                    onAction = onAction,
                    modifier = Modifier.conditional(isLoading) { blur(8.dp) },
                )
            }
        }

        if (isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Composable
private fun LoggedInContent(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isZypod = state.subscriptionState == SubscriptionState.ZypodCollaboration
    val hasSubscriptionSection = state.subscriptionState != SubscriptionState.Hidden

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 96.dp),
    ) {
        ProfileTopActions(
            isMusicMuted = state.isMusicMuted,
            onAction = onAction,
        )

        Spacer(modifier = Modifier.height(8.dp))
        UserInfoSection(state = state, onAction = onAction)
        Spacer(modifier = Modifier.height(if (isZypod) 16.dp else 24.dp))

        if (hasSubscriptionSection) {
            SubscriptionSection(
                subscriptionState = state.subscriptionState,
                onAction = onAction,
            )
            Spacer(modifier = Modifier.height(if (isZypod) 16.dp else 24.dp))
        }

        FavouritesSection(state = state, onAction = onAction)
    }
}

@Preview(name = "Profile Logged In", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProfileScreenPreview() {
    ProvideVidzyTheme {
        ProfileScreen(
            state =
                State(
                    pageState = PageState.ChildLoggedIn,
                    user =
                        UserUiModel(
                            ssoId = 1,
                            name = "امین سخا",
                            avatar = null,
                            age = 12,
                            userType = UserType.CHILD,
                            isAuthorized = false,
                            phoneNumber = null,
                        ),
                    isMusicMuted = false,
                    subscriptionState =
                        SubscriptionState.Active(
                            name = "اشتراک ماهانه",
                            remainingTime = FormattedTimeUiModel(12, 3, 20, 45),
                        ),
                    favouritesState = FavouritesState.Data,
                    favourites =
                        listOf(
                            Video(
                                postId = 1,
                                entityId = 1,
                                type = ProductType.Film,
                                name = "انیمیشن محبوب",
                                description = null,
                                thumbnail = null,
                                isFaved = true,
                                videoHash = null,
                                ageRange = null,
                                duration = null,
                            )
                        ),
                ),
            onAction = {},
        )
    }
}

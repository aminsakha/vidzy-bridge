package ir.vidzy.app.feature.profile

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.feature.profile.ProfileContract.Action
import ir.vidzy.app.feature.profile.ProfileContract.Effect
import ir.vidzy.app.feature.profile.ProfileContract.PageState
import ir.vidzy.app.feature.profile.ProfileContract.State
import ir.vidzy.app.feature.profile.ProfileContract.SubscriptionState
import ir.vidzy.app.feature.profile.component.FavouritesSection
import ir.vidzy.app.feature.profile.component.MustLoginContent
import ir.vidzy.app.feature.profile.component.ProfileDialogs
import ir.vidzy.app.feature.profile.component.ProfileTopActions
import ir.vidzy.app.feature.profile.component.SubscriptionSection
import ir.vidzy.app.feature.profile.component.UserInfoSection
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.model.Video
import ir.vidzy.app.R as AppR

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
    onInitializeMusic: (Boolean) -> Unit,
    onSetMusicMuted: (Boolean) -> Unit,
    onShowError: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onAction(Action.ScreenResumed)
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateToLogin -> onNavigateToLogin()
            Effect.NavigateToSubscription -> onNavigateToSubscription()
            Effect.NavigateToFavourites -> onNavigateToFavourites()
            Effect.NavigateToAbout -> onNavigateToAbout()
            Effect.NavigateToPrivacy -> onNavigateToPrivacy()
            Effect.RestartApp -> onRestartApp()
            is Effect.NavigateToVideo -> onNavigateToVideo(effect.video)
            is Effect.InitializeMusic -> onInitializeMusic(effect.isMuted)
            is Effect.SetMusicMuted -> onSetMusicMuted(effect.isMuted)
            is Effect.ShowError -> onShowError(effect.message.asString(context))
            is Effect.ShowMessage -> onShowMessage(effect.message.asString(context))
        }
    }

    ProfileScreen(state = uiState, onAction = onAction)
}

@Composable
private fun ProfileScreen(
    state: State,
    onAction: (Action) -> Unit,
) {
    val isLoading = state.pageState == PageState.Loading || state.isFullScreenLoading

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

        Crossfade(targetState = state.pageState, label = "ProfileContentState") { pageState ->
            when (pageState) {
                PageState.Loading -> Unit
                PageState.NotLoggedIn ->
                    MustLoginContent(onLoginClick = { onAction(Action.LoginClicked) })

                PageState.ChildLoggedIn,
                PageState.ParentLoggedIn -> {
                    LoggedInContent(
                        pageState = state.pageState,
                        user = state.currentUser,
                        phoneNumber = state.currentUser?.phoneNumber.orEmpty(),
                        isMusicMuted = state.isMusicMuted,
                        children = state.children,
                        areChildrenLoading = state.areChildrenLoading,
                        isBlockingLoading = state.isFullScreenLoading,
                        subscriptionState = state.subscriptionState,
                        areFavouritesLoading = state.areFavouritesLoading,
                        favourites = state.favourites,
                        onAboutClick = { onAction(Action.AboutClicked) },
                        onPrivacyClick = { onAction(Action.PrivacyClicked) },
                        onLogoutClick = { onAction(Action.LogoutClicked) },
                        onMusicClick = { onAction(Action.MusicToggleClicked) },
                        onChildClick = { onAction(Action.ChildClicked(it)) },
                        onBuySubscriptionClick = { onAction(Action.BuySubscriptionClicked) },
                        onMoreFavouritesClick = { onAction(Action.MoreFavouritesClicked) },
                        onFavouriteClick = { onAction(Action.FavouriteClicked(it)) },
                        onRemoveFavouriteClick = { onAction(Action.RemoveFavouriteClicked(it)) },
                        modifier = Modifier.conditional(isLoading) { blur(8.dp) },
                    )
                }
            }
        }

        if (isLoading) {
            VidzyLoadingOverlay()
        }

        ProfileDialogs(
            dialogState = state.dialogState,
            onDismiss = { onAction(Action.DialogDismissed) },
            onLogoutConfirm = { onAction(Action.LogoutConfirmed) },
            onRemoveFavouriteConfirm = { onAction(Action.RemoveFavouriteConfirmed(it)) },
            onSwitchChildConfirm = { onAction(Action.SwitchChildConfirmed(it)) },
        )
    }
}

@Composable
private fun LoggedInContent(
    pageState: PageState,
    user: UserUiModel?,
    phoneNumber: String,
    isMusicMuted: Boolean,
    children: List<UserUiModel>,
    areChildrenLoading: Boolean,
    isBlockingLoading: Boolean,
    subscriptionState: SubscriptionState,
    areFavouritesLoading: Boolean,
    favourites: List<Video>,
    onAboutClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onMusicClick: () -> Unit,
    onChildClick: (UserUiModel) -> Unit,
    onBuySubscriptionClick: () -> Unit,
    onMoreFavouritesClick: () -> Unit,
    onFavouriteClick: (Video) -> Unit,
    onRemoveFavouriteClick: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isZypod = subscriptionState == SubscriptionState.ZypodCollaboration

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(
                    top = 16.dp,
                    bottom =
                        dimensionResource(AppR.dimen.main_bottom_navigation_content_padding),
                ),
    ) {
        ProfileTopActions(
            isMusicMuted = isMusicMuted,
            onAboutClick = onAboutClick,
            onPrivacyClick = onPrivacyClick,
            onLogoutClick = onLogoutClick,
            onMusicClick = onMusicClick,
        )

        Spacer(modifier = Modifier.height(8.dp))
        UserInfoSection(
            pageState = pageState,
            user = user,
            phoneNumber = phoneNumber,
            children = children,
            areChildrenLoading = areChildrenLoading,
            isBlockingLoading = isBlockingLoading,
            onChildClick = onChildClick,
        )
        Spacer(modifier = Modifier.height(if (isZypod) 16.dp else 24.dp))

        SubscriptionSection(
            subscriptionState = subscriptionState,
            onBuySubscriptionClick = onBuySubscriptionClick,
        )
        Spacer(modifier = Modifier.height(if (isZypod) 16.dp else 24.dp))

        FavouritesSection(
            areFavouritesLoading = areFavouritesLoading,
            favourites = favourites,
            onMoreFavouritesClick = onMoreFavouritesClick,
            onFavouriteClick = onFavouriteClick,
            onRemoveFavouriteClick = onRemoveFavouriteClick,
        )
    }
}

@Preview(name = "Profile Logged In")
@Composable
private fun ProfileScreenPreview() {
    ProvideVidzyTheme {
        ProfileScreen(
            state =
                State(
                    pageState = PageState.ChildLoggedIn,
                    currentUser =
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
                        SubscriptionState.ZypodCollaboration,
                    areFavouritesLoading = false,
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
                                desktopCover = null
                            )
                        ),
                ),
            onAction = {},
        )
    }
}

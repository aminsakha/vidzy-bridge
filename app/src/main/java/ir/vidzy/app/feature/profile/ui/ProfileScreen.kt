package ir.vidzy.app.feature.profile.ui

import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.AppCompatImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileContract.Effect
import ir.vidzy.app.feature.profile.ui.ProfileContract.FavouritesState
import ir.vidzy.app.feature.profile.ui.ProfileContract.PageState
import ir.vidzy.app.feature.profile.ui.ProfileContract.State
import ir.vidzy.app.feature.profile.ui.ProfileContract.SubscriptionState
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.domain.model.*

private val ProfileHorizontalPadding = 16.dp
private val ProfileCardCorner = 8.dp
private val ProfilePanelShadow = 4.dp
private val FigmaPrimary = Color(0xFF6126C1)
private val FigmaPrimaryDark = Color(0xFF4E1F9A)
private val FigmaPrimaryContainer = Color(0xFFE8DEF8)
private val FigmaSecondary = Color(0xFFE6C518)
private val FigmaSecondaryContainer = Color(0xFFFBF5D8)
private val FigmaBorderVariant = Color(0xFFD1BCF2)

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
                .background(FigmaPrimary)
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
private fun BoxScope.ProfileBackgroundDecoration() {
    Box(
        modifier =
            Modifier
                .size(528.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 264.dp)
                .background(FigmaPrimaryDark, CircleShape)
    )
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
                .padding(horizontal = ProfileHorizontalPadding)
                .padding(top = 16.dp, bottom = 96.dp),
    ) {
        TopActions(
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

@Composable
private fun TopActions(
    isMusicMuted: Boolean,
    onAction: (Action) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileIconButton(
            iconRes = R.drawable.ic_profile_more_options,
            contentDescription = "more options",
            onClick = { onAction(Action.MoreOptionsClicked) },
        )
        ProfileIconButton(
            iconRes = if (isMusicMuted) R.drawable.ic_mute_bg_song else R.drawable.ic_play_bg_song,
            contentDescription = "background music",
            onClick = { onAction(Action.MusicClicked) },
        )
    }
}

@Composable
private fun FigmaGradientCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = ProfileCardCorner,
    shadowElevation: Dp = ProfilePanelShadow,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier =
            modifier
                .shadow(shadowElevation, shape = shape, clip = false)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.White,
                        0.42f to Color.White,
                        1.0f to FigmaSecondaryContainer,
                    )
                ),
        content = content,
    )
}

@Composable
private fun UserInfoSection(
    state: State,
    onAction: (Action) -> Unit,
) {
    val isExpanded = state.pageState == PageState.ChildLoggedIn && state.childrenExpanded
    val extraRows =
        if (isExpanded && !state.areChildrenLoading && !state.showChildrenEmpty) {
            (state.children.size - 2).coerceAtLeast(0) * 58
        } else {
            0
        }
    val cardHeight = if (isExpanded) 250.dp + extraRows.dp else 112.dp
    val bodyHeight = cardHeight - 32.dp

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(cardHeight)
    ) {
        FigmaGradientCard(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(bodyHeight),
        ) {
            when (state.pageState) {
                PageState.ParentLoggedIn ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        ParentProfileInfo(
                            phoneNumber = state.phoneNumber,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 80.dp, end = 14.dp),
                        )
                    }
                PageState.ChildLoggedIn ->
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(top = 14.dp, bottom = 8.dp),
                    ) {
                        ChildProfileInfo(
                            user = state.user,
                            childrenExpanded = state.childrenExpanded,
                            onAction = onAction,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 80.dp, end = 14.dp),
                        )

                        AnimatedVisibility(visible = state.childrenExpanded) {
                            ChildrenContent(
                                state = state,
                                onAction = onAction,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                        .padding(top = 10.dp),
                            )
                        }
                    }
                else -> Unit
            }
        }

        ProfileAvatar(
            imageHash = state.user?.avatar,
            contentDescription = state.user?.name,
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .size(64.dp),
        )
    }
}

@Composable
private fun ParentProfileInfo(
    phoneNumber: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.fragment_profile_phone_number),
            style =
                VidzyTheme.typography.paragraphLarge.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontWeight = FontWeight.Medium,
                ),
            maxLines = 1,
        )
        Text(
            text = phoneNumber,
            style =
                VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textBrand,
                ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ChildProfileInfo(
    user: UserUiModel?,
    childrenExpanded: Boolean,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = user?.name.orEmpty(),
                style =
                    VidzyTheme.typography.paragraphLarge.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Medium,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            val age = user?.age ?: 0
            if (age > 0) {
                Box(
                    modifier =
                        Modifier
                            .height(16.dp)
                            .width(1.dp)
                            .background(FigmaBorderVariant)
                )
                Text(
                    text =
                        buildString {
                            append(age)
                            append(stringResource(R.string.activity_profile_user_age_suffix))
                        },
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = VidzyTheme.colors.textBrand,
                        ),
                    maxLines = 1,
                )
            }
        }

        Row(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onAction(Action.ToggleChildrenClicked) }
                    .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        ) {
            Text(
                text = stringResource(R.string.activity_profile_login_with_other_children),
                style =
                    VidzyTheme.typography.caption.copy(
                        color = VidzyTheme.colors.textBrand,
                ),
                maxLines = 1,
            )
            Image(
                painter = painterResource(R.drawable.ic_arrow_white),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = if (childrenExpanded) 180f else 0f },
            )
        }
    }
}

@Composable
private fun ChildrenContent(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(FigmaPrimary)
        )
        when {
            state.areChildrenLoading -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(126.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    VidzyLoadingIndicator(isLoading = true, modifier = Modifier.size(40.dp))
                }
            }

            state.showChildrenEmpty -> {
                Text(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .padding(top = 18.dp),
                    text = stringResource(R.string.activity_profile_no_other_authorized_children),
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = VidzyTheme.colors.textBrand,
                            textAlign = TextAlign.Center,
                        ),
                )
            }

            else -> {
                state.children.forEach { child ->
                    ChildSwitchRow(child = child, onClick = { onAction(Action.ChildClicked(child)) })
                }
            }
        }
    }
}

@Composable
private fun ChildSwitchRow(
    child: UserUiModel,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(VidzyTheme.colors.brandPrimary)
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(57.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileAvatar(
                imageHash = child.avatar,
                contentDescription = child.name,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = child.name.orEmpty(),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SubscriptionSection(
    subscriptionState: SubscriptionState,
    onAction: (Action) -> Unit,
) {
    when (subscriptionState) {
        SubscriptionState.Hidden -> Unit
        SubscriptionState.WithoutSubscription ->
            WithoutSubscriptionCard(onClick = { onAction(Action.BuySubscriptionClicked) })
        is SubscriptionState.Active -> ActiveSubscriptionCard(subscriptionState)
        SubscriptionState.ZypodCollaboration -> ZypodSubscriptionCard()
    }
}

@Composable
private fun WithoutSubscriptionCard(onClick: () -> Unit) {
    FigmaGradientCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(108.dp),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.dialog_update_profile_no_subscription),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textOnSurface,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            VidzyButton(
                text = stringResource(R.string.dialog_update_buy_subscription),
                onClick = onClick,
                style = VidzyButtonStyle.Text.Filled.Secondary,
                buttonSpec = VidzyButtonSpec.Medium,
                buttonWidth = 312.dp,
            )
        }
    }
}

@Composable
private fun ActiveSubscriptionCard(subscription: SubscriptionState.Active) {
    FigmaGradientCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(108.dp),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subscription.name,
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = VidzyTheme.colors.textBrand,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.profile_activity_subscription_status_active),
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = FigmaSecondary,
                            fontWeight = FontWeight.Bold,
                        ),
                )
            }

            ProfileCountdownTimer(remainingTime = subscription.remainingTime)
        }
    }
}

@Composable
private fun ZypodSubscriptionCard() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ZypodBanner()
        ZypodFreeSubscriptionCard()
    }
}

@Composable
private fun ZypodBanner() {
    val shape = RoundedCornerShape(ProfileCardCorner)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(shape)
                .background(FigmaPrimary)
                .border(1.dp, FigmaBorderVariant, shape)
                .padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.profile_fragment_zypod_collaboration),
            style =
                VidzyTheme.typography.paragraphSmall.copy(
                    color = VidzyTheme.colors.textOnPrimary,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                ),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        Image(
            painter = painterResource(R.mipmap.zypod_collaboration_image),
            contentDescription = null,
            modifier = Modifier.size(112.dp),
        )
    }
}

@Composable
private fun ZypodFreeSubscriptionCard() {
    FigmaGradientCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(54.dp),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.profile_activity_free_zypod_subscription),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Medium,
                    ),
            )
            Text(
                text = stringResource(R.string.profile_activity_subscription_status_active),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = FigmaSecondary,
                        fontWeight = FontWeight.Bold,
                    ),
            )
        }
    }
}

@Composable
private fun FavouritesSection(
    state: State,
    onAction: (Action) -> Unit,
) {
    val shape = RoundedCornerShape(ProfileCardCorner)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(273.dp)
                .shadow(ProfilePanelShadow, shape = shape, clip = false)
                .clip(shape)
                .background(FigmaPrimaryContainer)
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.profile_favourites_title),
                    style =
                        VidzyTheme.typography.titleMedium.copy(
                            color = VidzyTheme.colors.textBrand,
                            fontWeight = FontWeight.Medium,
                        ),
                )

                if (state.favourites.size > 2) {
                    Row(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAction(Action.MoreFavouritesClicked) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.activity_profile_more_item),
                            style =
                                VidzyTheme.typography.caption.copy(
                                    color = VidzyTheme.colors.textBrand,
                                ),
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_more_items_purple),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            when (state.favouritesState) {
                FavouritesState.Loading -> {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        VidzyLoadingIndicator(isLoading = true)
                    }
                }

                FavouritesState.Empty -> EmptyFavouritesContent()

                FavouritesState.Data -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.favourites.take(3).forEach { video ->
                            FavouriteVideoRow(
                                video = video,
                                onClick = { onAction(Action.FavouriteClicked(video)) },
                                onRemoveClick = {
                                    onAction(Action.RemoveFavouriteClicked(video))
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavouritesContent() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(204.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.bg_no_favourites),
            contentDescription = null,
            modifier = Modifier.size(140.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.profile_favourites_empty_description),
            style =
                VidzyTheme.typography.paragraphSmall.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
        )
    }
}

@Composable
private fun FavouriteVideoRow(
    video: Video,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(2.dp, shape = shape, clip = false)
                .clip(shape)
                .background(Color.White)
                .border(1.dp, FigmaBorderVariant, shape)
                .clickable(onClick = onClick),
    ) {
        Box(
            modifier =
                Modifier
                    .size(148.dp)
                    .align(Alignment.CenterEnd)
                    .absoluteOffset(x = (-51).dp)
                    .background(FigmaSecondaryContainer, CircleShape)
        )

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileNetworkImage(
                imageHash = video.thumbnail,
                modifier =
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(4.dp)),
            )

            Text(
                modifier = Modifier.weight(1f),
                text = video.name,
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Medium,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemoveClick),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_delete_download),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun MustLoginContent(onAction: (Action) -> Unit) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = ProfileHorizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        FigmaGradientCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.layout_must_login_description),
                    style =
                        VidzyTheme.typography.paragraphLarge.copy(
                            color = VidzyTheme.colors.textOnSurface,
                            textAlign = TextAlign.Center,
                        ),
                )
                VidzyButton(
                    text = stringResource(R.string.layout_login_register_or_login),
                    onClick = { onAction(Action.LoginClicked) },
                    style = VidzyButtonStyle.Text.Filled.Primary,
                    buttonSpec = VidzyButtonSpec.Medium,
                )
            }
        }
    }
}

@Composable
private fun ProfileCountdownTimer(remainingTime: FormattedTimeUiModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Top,
    ) {
        CountdownGroup(
            value = remainingTime.day.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_day),
        )
        CountdownGroup(
            value = remainingTime.hour.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_hour),
        )
        CountdownGroup(
            value = remainingTime.minute.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_minute),
        )
        CountdownGroup(
            value = remainingTime.seconds.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_second),
        )
    }
}

@Composable
private fun CountdownGroup(
    value: String,
    label: String,
) {
    Column(
        modifier = Modifier.width(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CountdownNumber(value = value)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style =
                VidzyTheme.typography.caption.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun CountdownNumber(value: String) {
    val fontSize = if (value.length > 2) 16.sp else 20.sp
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(35.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF9B73DD))
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(17.5.dp)
                    .align(Alignment.TopCenter)
                    .background(Color(0xFFA37AE5))
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.Center)
                    .background(Color.White.copy(alpha = 0.22f))
        )
        Text(
            text = value,
            modifier = Modifier.align(Alignment.Center),
            style =
                VidzyTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ProfileIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
private fun ProfileAvatar(
    imageHash: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier.clip(CircleShape),
        factory = { context ->
            AppCompatImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageResource(R.mipmap.ic_default_avatar)
            }
        },
        update = { imageView ->
            imageView.contentDescription = contentDescription
            imageView.loadAvatar(imageHash)
        },
    )
}

@Composable
private fun ProfileNetworkImage(
    imageHash: String?,
    modifier: Modifier = Modifier,
) {
    val cornerRadiusPx = with(LocalDensity.current) { 4.dp.roundToPx() }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AppCompatImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
        },
        update = { imageView ->
            imageView.contentDescription = imageHash
            imageView.loadImageWithRoundedCorners(imageHash, cornerRadiusPx)
        },
    )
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

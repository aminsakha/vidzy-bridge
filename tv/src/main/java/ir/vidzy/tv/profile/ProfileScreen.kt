package ir.vidzy.tv.profile

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.BaseCard
import ir.vidzy.tv.coreUi.component.CountDownTimer
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoDetailItemList
import ir.vidzy.tv.coreUi.component.dialogs.ConfirmationDialog
import ir.vidzy.tv.coreUi.component.model.ProfileDetailModel
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.model.AboutVidzyItemModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.profile.ProfileViewModel.Event
import ir.vidzy.tv.profile.components.ChildrenListItem
import ir.vidzy.tv.profile.components.model.ChildrenItemModel

@Composable
fun ProfileScreen() {
    val viewModel = hiltViewModel<ProfileViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val toast = LocalToast.current
    val navigation = LocalNavigation.current

    LaunchedEffect(Unit) {
        viewModel.onLaunch()
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            Event.NotLoggedIn -> {
                navigation.navigate(Screen.NeedLoginDialog.route)
            }

            Event.UserLoggedOut -> {
                navigation.navigate(Screen.Splash.route) {
                    popUpTo(Screen.Profile.route) {
                        inclusive = true
                    }
                }
            }

            is Event.Toast -> {
                toast.showToast(event.message)
            }
        }
    }

    ProfileScreenContent(
        state = state,
        onBuySubscriptionClick = {
            navigation.navigate(Screen.SubscriptionPlansList.route)
        },
        onAboutVidzyClick = { id ->
            navigation.navigate(getRoute(id))
        },
        onLogoutClick = viewModel::showLogoutDialog,
        onChildClick = viewModel::switchAuthorizedChild,
        onConfirmLogoutClick = viewModel::logout,
        onDismissLogoutDialog = viewModel::hideLogoutDialog,
        onFilmItemClick = { id ->
            navigation.navigate(Screen.MoviesDetail.withArg(id))
        },
        onSerialItemClick = { id ->
            navigation.navigate(Screen.SerialDetail.withArg(id))
        },
        onSeasonItemClick = { id ->
            navigation.navigate(Screen.SerialEpisodeDetail.withArg(id))
        }
    )


}

@Composable
fun ProfileScreenContent(
    state: ProfileViewModel.State,
    onBuySubscriptionClick: () -> Unit,
    onAboutVidzyClick: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    onChildClick: (Long) -> Unit,
    onFilmItemClick: (Long) -> Unit,
    onSerialItemClick: (Long) -> Unit,
    onConfirmLogoutClick: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    onSeasonItemClick: (Long) -> Unit
) {
    MainBackground {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {


            state.profileDetail?.let {
                ProfileDetail(
                    profileDetail = it,
                    userPhoneNumber = state.phoneNumber,
                    children = state.childrenList,
                    onItemClick = onChildClick
                )

                Spacer(Modifier.height(16.dp))

                CountDownTimer(
                    subsName = state.purchasedSubscriptionName,
                    timer = state.subscriptionTimeEnds,
                    onBuySubscription = onBuySubscriptionClick
                )

                Spacer(Modifier.height(16.dp))

                ProfileAboutVidzyList(
                    onItemClick = onAboutVidzyClick,
                    onLogoutClick = onLogoutClick
                )

                Spacer(Modifier.height(20.dp))

                ProfileFavoriteList(
                    data = state.favouritesVideos,
                    onFilmItemClick = onFilmItemClick,
                    onSerialItemClick = onSerialItemClick,
                    onSeasonItemClick = onSeasonItemClick
                )
            }

        }

        (state.authorizedChildrenState.isLoading ||
                state.removeFavouritesState.isLoading ||
                state.switchAuthorizedChildState.isLoading).Loading()

        ConfirmationDialog(
            showDialog = state.showLogoutDialog,
            description = R.string.dialog_logout_message,
            buttonAcceptText = R.string.button_confirm_text,
            buttonDeniedText = R.string.button_cancel_text,
            onConfirm = onConfirmLogoutClick,
            onDenied = onDismissLogoutDialog,
            onDismiss = onDismissLogoutDialog
        )

    }
}

@Composable
fun ProfileDetail(
    profileDetail: ProfileDetailModel,
    userPhoneNumber: String,
    children: List<ChildrenItemModel>,
    onItemClick: (Long) -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }
    var shouldShowChildrenList by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        label = "scaleAnim"
    )

    val padding by animateDpAsState(
        targetValue = if (isFocused) 6.dp else 0.dp,
        label = "padding"
    )

    val rotation by animateFloatAsState(
        targetValue = if (shouldShowChildrenList) 180f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .padding(top = 18.dp)
            .fillMaxWidth(0.5f)
    ) {

        BaseCard(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 35.dp)
                .wrapContentHeight()
                .fillMaxWidth()
        ) {

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(top = 35.dp)
            ) {

                Row(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier
                            .align(Alignment.Bottom)
                            .fillMaxHeight()
                            .onFocusChanged { focusState ->
                                isFocused = focusState.isFocused
                            }
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {}
                    ) {

                        Text(
                            text = if (profileDetail.isParentLoggedIn()) stringResource(R.string.profile_phone_number)
                            else profileDetail.name ?: "",
                            style = AppTextStyles.textPurple,
                            modifier = Modifier.align(Alignment.Bottom)
                        )

                        if (!profileDetail.isParentLoggedIn())
                            VerticalDivider(
                                thickness = 1.dp,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .background(Primary500)
                                    .height(20.dp)
                                    .align(Alignment.Bottom),
                                color = Primary500
                            )

                        Text(
                            text = if (profileDetail.isParentLoggedIn()) userPhoneNumber
                            else "${profileDetail.age}ساله ",
                            style = AppTextStyles.textPurple,
                            modifier = Modifier.align(Alignment.Bottom)
                        )

                    }

                    if (!profileDetail.isParentLoggedIn() && children.isNotEmpty())
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier
                                .align(Alignment.Bottom)
                                .fillMaxHeight()
                                .padding(end = padding, bottom = padding)
                                .onFocusChanged { focusState ->
                                    isFocused = focusState.isFocused
                                }
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    shouldShowChildrenList = !shouldShowChildrenList
                                }
                        ) {

                            Text(
                                text = if (profileDetail.isParentLoggedIn()) userPhoneNumber
                                else stringResource(R.string.profile_children_login_text),
                                style = AppTextStyles.textPurple,
                                modifier = Modifier.align(Alignment.Bottom)
                            )

                            Spacer(
                                modifier = Modifier.width(6.dp)
                            )

                            Image(
                                painter = painterResource(R.drawable.ic_more_children),
                                contentDescription = null,
                                modifier = Modifier
                                    .align(Alignment.Bottom)
                                    .graphicsLayer {
                                        rotationZ = rotation
                                    }
                            )
                        }

                }

                if (shouldShowChildrenList && children.isNotEmpty()) {

                    VerticalDivider(
                        thickness = 1.dp,
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .background(Primary500)
                            .height(1.dp)
                            .fillMaxWidth()
                            .align(Alignment.CenterHorizontally),
                        color = Primary500
                    )

                    ChildrenList(
                        children = children,
                        onItemClick = onItemClick
                    )

                }
            }
        }

        if (!profileDetail.isParentLoggedIn())
            AsyncImage(
                model = profileDetail.avatar.createImageUrl(),
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_user_profile_place_holder),
                error = painterResource(R.drawable.ic_user_profile_place_holder),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(AbsoluteAlignment.TopRight)
                    .padding(start = 12.dp)
                    .size(70.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .border(width = 2.dp, color = white, shape = RoundedCornerShape(100.dp))
            )
    }

}

@Composable
fun ChildrenList(children: List<ChildrenItemModel>, onItemClick: (Long) -> Unit) {
    children.forEachIndexed { index, child ->
        ChildrenListItem(
            data = child,
            isLastIndex = index == children.size - 1,
            onItemClick = onItemClick
        )
    }
}

//About us
@Composable
fun ProfileAboutVidzyList(onItemClick: (Int) -> Unit, onLogoutClick: () -> Unit) {

    val aboutItemList = listOf(
        AboutVidzyItemModel(
            id = 0,
            title = R.string.profile_about_page,
            icon = R.drawable.ic_about_us
        ),
        AboutVidzyItemModel(
            id = 1,
            title = R.string.profile_privacy,
            icon = R.drawable.ic_privacy
        ),
        AboutVidzyItemModel(
            id = 2,
            title = R.string.profile_log_out,
            icon = R.drawable.ic_logout
        )
    )

    BaseCard(
        modifier = Modifier
            .fillMaxWidth(0.5f)
            .height(50.dp)
    ) {
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(aboutItemList.size) {
                ProfileAboutVidzyItem(aboutItemList[it]) { id ->
                    if (id == 2)
                        onLogoutClick()
                    else
                        onItemClick(id)
                }
            }
        }
    }

}

@Composable
fun ProfileAboutVidzyItem(data: AboutVidzyItemModel, onItemClick: (Int) -> Unit) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    Row(
        modifier = Modifier
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onItemClick(data.id)
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(data.icon),
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )

        Spacer(
            modifier = Modifier.width(4.dp)
        )

        Text(
            text = stringResource(data.title),
            style = AppTextStyles.textPurpleSmall
        )

    }

}

// Favorite list
@Composable
fun ProfileFavoriteList(
    data: List<VideoItemModel>,
    onFilmItemClick: (Long) -> Unit,
    onSerialItemClick: (Long) -> Unit,
    onSeasonItemClick: (Long) -> Unit
) {

    if (data.isNotEmpty())
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = AbsoluteAlignment.Right
        ) {

            Text(
                text = stringResource(R.string.profile_favorite_list_title_text),
                style = AppTextStyles.textWhite,
                modifier = Modifier
                    .padding(start = 80.dp)
            )

            LazyRow {
                items(data.size) {
                    VideoDetailItemList(
                        data = data[it],
                        index = it,
                        startPadding = 80,
                        endPadding = 80,
                        dataSize = data.size,
                        onFocusedItem = {},
                        onItemClick = { id ->
                            when (data[it].type) {
                                ProductType.Serial -> onSerialItemClick(id)
                                ProductType.Season -> onSeasonItemClick(id)
                                else -> onFilmItemClick(id)
                            }
                        }
                    )
                }
            }
        }

}

private fun getRoute(id: Int): String = when (id) {
    0 -> Screen.AboutUs.route
    1 -> Screen.Privacy.route
    else -> ""
}
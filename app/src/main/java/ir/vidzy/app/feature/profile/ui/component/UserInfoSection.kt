package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.theme.VidzyColors
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileContract.PageState
import ir.vidzy.app.feature.profile.ui.ProfileContract.State
import ir.vidzy.app.model.UserUiModel

@Composable
internal fun UserInfoSection(
    state: State,
    onAction: (Action) -> Unit,
) {
   // val isExpanded = state.pageState == PageState.ChildLoggedIn && state.childrenExpanded
//    val extraRows =
//        if (isExpanded && !state.areChildrenLoading && !state.showChildrenEmpty) {
//            (state.children.size - 2).coerceAtLeast(0) * 58
//        } else {
//            0
//        }
//    val cardHeight = if (isExpanded) 250.dp + extraRows.dp else 112.dp
//    val bodyHeight = cardHeight - 32.dp

    Box(
        modifier =
            Modifier
                .fillMaxWidth()

           //     .height(cardHeight)
    ) {
        VidzySurface(
            modifier =
                Modifier.animateContentSize(
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        )
                )
                  //  .align(Alignment.BottomCenter)
                    .fillMaxWidth()
//                    .animateContentSize(
//                        animationSpec =
//                            spring(
//                                dampingRatio = Spring.DampingRatioHighBouncy,
//                                stiffness = Spring.StiffnessLow,
//                            )
//                    )
                    //.height(bodyHeight)
            ,
        ) {
            Crossfade(targetState = state.pageState, label = "ProfileUserInfoState") { pageState ->
                when (pageState) {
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
                                        .padding(end = 8.dp, start = 8.dp, top = 32.dp),
                            )

                            AnimatedVisibility(
                                visible = state.childrenExpanded,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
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
    Row(
        modifier = modifier.padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = user?.name.orEmpty(),
            style =
                VidzyTheme.typography.titleSmall.copy(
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
                        .padding(horizontal = 8.dp)
                        .height(16.dp)
                        .width(1.dp)
                        .background(VidzyTheme.colors.borderDefault)

            )
            Text(
                text =
                    buildString {
                        append(age)
                        append(stringResource(R.string.activity_profile_user_age_suffix))
                    },
                style =
                    VidzyTheme.typography.titleSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                    ),
                maxLines = 1,
            )
        }

        Spacer(Modifier.weight(1f))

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
                    VidzyTheme.typography.titleSmall.copy(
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
                    .background(VidzyTheme.colors.brandPrimary)
        )
        Crossfade(
            targetState = state.toChildrenContentState(),
            label = "ProfileChildrenState",
        ) { childrenContentState ->
            when (childrenContentState) {
                ChildrenContentState.Loading -> {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        VidzyLoadingIndicator(
                            isLoading = true,
                            modifier = Modifier.size(40.dp),
                            color = VidzyTheme.colors.brandPrimary
                        )
                    }
                }

                ChildrenContentState.Empty -> {
                    Text(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                            //    .height(126.dp)
                                .padding(top = 18.dp),
                        text = stringResource(R.string.activity_profile_no_other_authorized_children),
                        style =
                            VidzyTheme.typography.titleSmall.copy(
                                color = VidzyTheme.colors.textBrand,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            ),
                    )
                }

                ChildrenContentState.Data -> {
                    state.children.forEachIndexed { index, child ->
                        ChildSwitchRow(
                            child = child,
                            showTopDivider = index > 0,
                            onClick = { onAction(Action.ChildClicked(child)) },
                        )
                    }
                }
            }
        }
    }
}

private enum class ChildrenContentState {
    Loading,
    Empty,
    Data,
}

private fun State.toChildrenContentState(): ChildrenContentState =
    when {
        areChildrenLoading -> ChildrenContentState.Loading
        showChildrenEmpty -> ChildrenContentState.Empty
        else -> ChildrenContentState.Data
    }

@Composable
private fun ChildSwitchRow(
    child: UserUiModel,
    showTopDivider: Boolean,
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
        if (showTopDivider) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(VidzyTheme.colors.brandPrimary)
            )
        }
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
                    VidzyTheme.typography.titleSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

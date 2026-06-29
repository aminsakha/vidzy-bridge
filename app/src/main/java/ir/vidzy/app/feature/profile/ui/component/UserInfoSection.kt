package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.avatar.VidzyAvatar
import ir.kidzyland.core.ui.components.avatar.VidzyAvatarSize
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.PageState
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.util.extension.createImageUrl

@Composable
internal fun UserInfoSection(
    pageState: PageState,
    user: UserUiModel?,
    phoneNumber: String,
    children: List<UserUiModel>,
    areChildrenLoading: Boolean,
    isBlockingLoading: Boolean,
    onChildClick: (UserUiModel) -> Unit,
) {
    var childrenExpanded by rememberSaveable(user?.ssoId) { mutableStateOf(false) }
    val isChildrenExpanded = pageState == PageState.ChildLoggedIn && childrenExpanded

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
    ) {
        VidzySurface(
            modifier =
                Modifier
                    .animateContentSize(
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            )
                    )
                    .padding(top = 32.dp)
                    .fillMaxWidth(),
        ) {
            Crossfade(targetState = pageState, label = "ProfileUserInfoState") { currentPageState ->
                when (currentPageState) {
                    PageState.ParentLoggedIn ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            ParentProfileInfo(
                                phoneNumber = phoneNumber,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 34.dp, bottom = 24.dp, start = 8.dp),
                            )
                        }

                    PageState.ChildLoggedIn ->
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .padding(top = 14.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            ChildProfileInfo(
                                user = user,
                                childrenExpanded = isChildrenExpanded,
                                onToggleChildrenClick = {
                                    if (!isBlockingLoading) {
                                        childrenExpanded = !childrenExpanded
                                    }
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            end = 8.dp,
                                            start = 8.dp,
                                            bottom = 20.dp,
                                            top = 4.dp
                                        ),
                            )

                            if (isChildrenExpanded)
                                ChildrenContent(
                                    children = children,
                                    isLoading = areChildrenLoading,
                                    onChildClick = onChildClick,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp)
                                            .padding(top = 10.dp),
                                )
                        }

                    else -> Unit
                }
            }
        }

        VidzyAvatar(
            size = VidzyAvatarSize.Large,
            imageUrl = user?.avatar.toProfileImageUrl(),
            placeholderRes = R.mipmap.ic_default_avatar,
            contentDescription = user?.name,
            modifier =
                Modifier
                    .offset {
                        IntOffset(x = 8.dp.roundToPx(), y = 0)
                    }
                    .align(Alignment.TopStart)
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
                VidzyTheme.typography.titleSmall.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontWeight = FontWeight.Medium,
                ),
            maxLines = 1,
        )
        Text(
            text = phoneNumber,
            style =
                VidzyTheme.typography.titleSmall.copy(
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
    onToggleChildrenClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (childrenExpanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "ProfileChildrenArrowRotation",
    )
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
                    .clickable(onClick = onToggleChildrenClick)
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
                        .graphicsLayer { rotationZ = arrowRotation },
            )
        }
    }
}

@Composable
private fun ChildrenContent(
    children: List<UserUiModel>,
    isLoading: Boolean,
    onChildClick: (UserUiModel) -> Unit,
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
            targetState = getChildrenContentState(isLoading = isLoading, children = children),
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
                    children.forEachIndexed { index, child ->
                        ChildSwitchRow(
                            child = child,
                            showTopDivider = index > 0,
                            onClick = { onChildClick(child) },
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

private fun getChildrenContentState(
    isLoading: Boolean,
    children: List<UserUiModel>,
): ChildrenContentState =
    when {
        isLoading -> ChildrenContentState.Loading
        children.isEmpty() -> ChildrenContentState.Empty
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
            VidzyAvatar(
                size = VidzyAvatarSize.Medium,
                imageUrl = child.avatar.toProfileImageUrl(),
                placeholderRes = R.mipmap.ic_default_avatar,
                contentDescription = child.name,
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

private fun String?.toProfileImageUrl(): String? =
    takeUnless { it.isNullOrBlank() }?.let(::createImageUrl)

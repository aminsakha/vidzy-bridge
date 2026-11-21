package ir.kidzyland.story.feature.profile.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.avatar.ParandeAvatar
import ir.kidzyland.core.ui.components.avatar.ParandeAvatarSize
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.displayName
import ir.kidzyland.domain.models.profile.isAuthorizedChild
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.profile.ProfileContract.Action
import ir.kidzyland.story.feature.profile.ProfileContract.Confirmation
import ir.kidzyland.story.feature.profile.ProfileContract.State

@Composable
internal fun ProfileHeader(state: State, onAction: (Action) -> Unit) {
    val statusBarHeight = with(LocalDensity.current) { WindowInsets.safeDrawing.getTop(this).toDp() }
    val sideInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        Image(
            painterResource(R.drawable.profile_cover),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f),
            contentScale = ContentScale.Crop,
        )

        state.user?.let { user ->
            ProfileSurface(
                color = ParandeTheme.colors.surfaceCard,
                modifier = Modifier
                    .padding(top = (maxWidth / 2 - 25.dp).coerceAtLeast(0.dp))
                    .windowInsetsPadding(sideInsets)
                    .padding(horizontal = 24.dp),
                radius = 8.dp,
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 6.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileUserRow(user, Modifier.weight(1f), showAge = user.isAuthorizedChild)
                        val expanded = state.isChildSelectorExpanded
                        val rotation by animateFloatAsState(
                            targetValue = if (expanded) 90f else -90f,
                            animationSpec = tween(220),
                            label = "ChildSelectorArrow",
                        )
                        val description = stringResource(R.string.profile_accounts)
                        val expansion = stringResource(
                            if (expanded) R.string.profile_children_expanded else R.string.profile_children_collapsed,
                        )
                        ParandeIconButton(
                            icon = R.drawable.ic_profile_more,
                            onClick = { onAction(Action.ChildSelectorClicked) },
                            size = ParandeButtonSize.Tiny,
                            style = ParandeButtonStyle.Outline,
                            enabled = !state.accountActionInProgress,
                            modifier = Modifier.semantics {
                                contentDescription = description
                                stateDescription = expansion
                            },
                            iconContent = {
                                Image(
                                    painterResource(R.drawable.ic_profile_more),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp).rotate(rotation),
                                    colorFilter = ColorFilter.tint(
                                        if (state.accountActionInProgress) ParandeTheme.colors.onSurfaceDisable
                                        else ParandeTheme.colors.brandPrimary,
                                    ),
                                )
                            },
                        )
                    }
                    AnimatedVisibility(
                        visible = state.isChildSelectorExpanded,
                        enter = expandVertically(animationSpec = tween(220)) + fadeIn(tween(180)),
                        exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(tween(160)),
                    ) {
                        AnimatedContent(
                            targetState = if (user.isAuthorizedChild) {
                                state.authorizedChildren.takeUnless { state.accountActionInProgress }
                            } else {
                                emptyList()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            transitionSpec = {
                                (fadeIn(tween(180)) togetherWith fadeOut(tween(180))) using
                                    SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
                            },
                            label = "AuthorizedChildren",
                        ) { children ->
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                when {
                                    children == null -> ParandeLoadingIndicator(
                                        modifier = Modifier.padding(8.dp),
                                    )

                                    children.isEmpty() -> Text(
                                        text = stringResource(R.string.profile_no_other_children),
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        color = ParandeTheme.colors.textBrand,
                                        style = ParandeTheme.typography.bodyLarge,
                                    )

                                    else -> children.forEach { child ->
                                        HorizontalDivider(
                                            modifier = Modifier.padding(top = 7.dp),
                                            color = ParandeTheme.colors.borderVariant,
                                        )
                                        ProfileUserRow(
                                            child,
                                            Modifier.fillMaxWidth()
                                                .clickable(
                                                    role = Role.Button,
                                                    onClick = { onAction(Action.ChildClicked(child.ssoId)) },
                                                )
                                                .padding(top = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val menuDescription = stringResource(R.string.profile_menu)
        ParandeIconButton(
            icon = R.drawable.ic_profile_menu,
            onClick = {},
            iconGlyphSize = 24.dp,
            modifier = Modifier.align(Alignment.TopStart)
                .windowInsetsPadding(sideInsets)
                .padding(start = 24.dp, top = maxOf(24.dp, statusBarHeight))
                .semantics { contentDescription = menuDescription },
        )
    }
}

@Composable
private fun ProfileUserRow(user: User, modifier: Modifier = Modifier, showAge: Boolean = false) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ParandeAvatar(
            imageModel = user.avatar?.takeIf(String::isNotBlank) ?: R.drawable.profile_avatar,
            size = ParandeAvatarSize.Large,
        )
        Text(
            user.displayName,
            style = ParandeTheme.typography.bodyLarge,
            color = ParandeTheme.colors.textBrand,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        val age = user.age ?: 0
        if (showAge && age > 0) {
            Text(
                stringResource(R.string.profile_age, age),
                modifier = Modifier.padding(start = 4.dp),
                style = ParandeTheme.typography.bodyLarge,
                color = ParandeTheme.colors.onSurfaceCard,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun ProfileDialogs(state: State, onAction: (Action) -> Unit) {
    val confirmation = state.confirmation ?: return
    ParandeConfirmationDialog(
        title = when (confirmation) {
            is Confirmation.Download -> stringResource(R.string.downloads_delete_confirmation)
            is Confirmation.Favorite -> stringResource(R.string.favorites_remove_confirmation_title)
            is Confirmation.SwitchChild -> stringResource(R.string.profile_switch_confirm, confirmation.child.displayName)
            Confirmation.Logout -> stringResource(R.string.profile_logout_confirm)
        },
        confirmText = stringResource(
            when (confirmation) {
                is Confirmation.SwitchChild -> R.string.profile_accounts
                Confirmation.Logout -> R.string.profile_logout
                else -> R.string.favorites_remove_confirm
            },
        ),
        dismissText = stringResource(R.string.favorites_remove_cancel),
        onConfirm = { onAction(Action.Confirm) },
        onDismissRequest = { onAction(Action.DismissConfirmation) },
    )
}

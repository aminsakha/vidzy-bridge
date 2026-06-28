package ir.vidzy.app.feature.profile.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action

@Composable
internal fun BoxScope.ProfileBackgroundDecoration() {
    Box(
        modifier =
            Modifier
                .size(528.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 264.dp)
                .background(VidzyTheme.colors.backgroundBrand, CircleShape)
    )
}

@Composable
internal fun ProfileTopActions(
    isMusicMuted: Boolean,
    onAction: (Action) -> Unit,
) {
    var isMoreOptionsMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            ProfileIconButton(
                iconRes = R.drawable.ic_profile_more_options,
                contentDescription = "more options",
                onClick = { isMoreOptionsMenuExpanded = true },
            )
            ProfileMoreOptionsMenu(
                expanded = isMoreOptionsMenuExpanded,
                onDismiss = { isMoreOptionsMenuExpanded = false },
                onAboutClick = {
                    isMoreOptionsMenuExpanded = false
                    onAction(Action.AboutClicked)
                },
                onPrivacyClick = {
                    isMoreOptionsMenuExpanded = false
                    onAction(Action.PrivacyClicked)
                },
                onLogoutClick = {
                    isMoreOptionsMenuExpanded = false
                    onAction(Action.LogoutClicked)
                },
            )
        }
        ProfileIconButton(
            iconRes = if (isMusicMuted) R.drawable.ic_mute_bg_song else R.drawable.ic_play_bg_song,
            contentDescription = "background music",
            onClick = { onAction(Action.MusicClicked) },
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
private fun ProfileMoreOptionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onAboutClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        ProfileMoreOptionsMenuItem(
            iconRes = R.drawable.ic_about_us,
            text = stringResource(R.string.login_about_page),
            onClick = onAboutClick,
        )
        ProfileMoreOptionsMenuItem(
            iconRes = R.drawable.ic_privacy,
            text = stringResource(R.string.login_privacy),
            onClick = onPrivacyClick,
        )
        ProfileMoreOptionsMenuItem(
            iconRes = R.drawable.ic_logout,
            text = stringResource(R.string.activity_profile_log_out_title),
            onClick = onLogoutClick,
        )
    }
}

@Composable
private fun ProfileMoreOptionsMenuItem(
    @DrawableRes iconRes: Int,
    text: String,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style =
                    VidzyTheme.typography.titleMedium.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Bold,
                    ),
            )
        },
        leadingIcon = {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )
        },
        onClick = onClick,
    )
}

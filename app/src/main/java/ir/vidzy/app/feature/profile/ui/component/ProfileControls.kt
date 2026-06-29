package ir.vidzy.app.feature.profile.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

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
    onAboutClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onMusicClick: () -> Unit,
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
                    onAboutClick()
                },
                onPrivacyClick = {
                    isMoreOptionsMenuExpanded = false
                    onPrivacyClick()
                },
                onLogoutClick = {
                    isMoreOptionsMenuExpanded = false
                    onLogoutClick()
                },
            )
        }
        MusicProfileIconButton(
            isMusicMuted = isMusicMuted,
            onClick = onMusicClick,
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


@Composable
private fun MusicProfileIconButton(
    isMusicMuted: Boolean,
    onClick: () -> Unit,
) {
    val lineColor = VidzyTheme.colors.textBrand
    val slashProgress by animateFloatAsState(
        targetValue = if (isMusicMuted) 1f else 0f,
        animationSpec =
            tween(
                durationMillis = 250,
                easing = FastOutSlowInEasing,
            ),
        label = "ProfileMusicSlashProgress",
    )

    Box(
        modifier =
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VidzyTheme.colors.onPrimary)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_play_bg_song),
            contentDescription = "background music",
            modifier = Modifier.size(32.dp),
        )

        Canvas(modifier = Modifier.matchParentSize()) {
            if (slashProgress > 0f) {
                val start = Offset(
                    x = size.width * 0.22f,
                    y = size.height * 0.18f,
                )
                val end = Offset(
                    x = start.x + (size.width * 0.56f * slashProgress),
                    y = start.y + (size.height * 0.64f * slashProgress),
                )

                drawLine(
                    color = lineColor,
                    start = start,
                    end = end,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
package ir.vidzy.app.feature.profile.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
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

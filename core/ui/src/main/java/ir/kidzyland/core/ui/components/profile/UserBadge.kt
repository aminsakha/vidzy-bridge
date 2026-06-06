package ir.kidzyland.core.ui.components.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.avatar.ParandeAvatar
import ir.kidzyland.core.ui.components.avatar.ParandeAvatarSize
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun UserBadge(
    modifier: Modifier = Modifier,
    name: String,
    imageUrl: String? = null,
    @DrawableRes imageRes: Int? = null,
) {

    Box(modifier = modifier) {
        Box(
            modifier =
                Modifier.width(200.dp)
                    .height(48.dp)
                    .align(Alignment.Center)
                    .background(ParandeTheme.colors.surfaceCardContainer, RoundedCornerShape(48.dp))
                    .border(
                        2.dp,
                        ParandeTheme.colors.borderDivider,
                        androidx.compose.foundation.shape.RoundedCornerShape(48.dp),
                    )
                    .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name,
                style = ParandeTheme.typography.labelSmall,
                color = ParandeTheme.colors.textOnSurface,
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
        }

        ParandeAvatar(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp),
            size = ParandeAvatarSize.Medium,
            imageUrl = imageUrl,
            imageRes = imageRes,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4)
@Composable
private fun UserBadgeLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        UserBadge(
            name = "مازیار فراهانی",
            imageRes = R.drawable.ic_placeholder_avatar_core_version,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun UserBadgeDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        UserBadge(
            name = "مازیار فراهانی",
            imageRes = R.drawable.ic_placeholder_avatar_core_version,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4)
@Composable
private fun UserBadgeLongNamePreview() {
    ProvideParandeTheme(darkTheme = false) {
        UserBadge(
            name = "مازیار فراهانی بسیار طولانی برای تست مارکی",
            imageRes = R.drawable.ic_placeholder_avatar_core_version,
        )
    }
}

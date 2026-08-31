package ir.kidzyland.core.ui.components.avatar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeAvatarSize(val size: Dp) {
    Small(size = 32.dp),
    Medium(size = 40.dp),
    Large(size = 48.dp),
    Giant(size = 64.dp),
}

@Composable
fun ParandeAvatar(
    modifier: Modifier = Modifier,
    size: ParandeAvatarSize,
    imageUrl: String? = null,
    @DrawableRes imageRes: Int? = null,
) {
    Box(
        modifier =
            modifier
                .size(size.size)
                .clip(CircleShape)
                .border(2.dp, ParandeTheme.colors.textOnPrimary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            modifier = Modifier.fillMaxSize().clip(CircleShape),
            model = imageUrl ?: imageRes,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.ic_placeholder_avatar_core_version),
            fallback = painterResource(R.drawable.ic_placeholder_avatar_core_version),
            placeholder = painterResource(R.drawable.ic_placeholder_avatar_core_version),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4)
@Composable
private fun ParandeAvatarLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            listOf(
                    "Giant" to ParandeAvatarSize.Giant,
                    "Large" to ParandeAvatarSize.Large,
                    "Medium" to ParandeAvatarSize.Medium,
                    "Small" to ParandeAvatarSize.Small,
                )
                .forEach { (title, size) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            modifier = Modifier.width(100.dp),
                            text = title,
                            style = ParandeTheme.typography.titleLarge,
                            color = ParandeTheme.colors.textOnPrimary,
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ParandeAvatar(
                                size = size,
                                imageRes = R.drawable.ic_placeholder_avatar_core_version,
                            )

                            ParandeAvatar(size = size)
                        }
                    }
                }
        }
    }
}

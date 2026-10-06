package ir.kidzyland.core.ui.components.avatar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyAvatarSize {
    Giant,
    Large,
    Medium,
    Small,
    Tiny,
}

@Composable
fun VidzyAvatar(
    modifier: Modifier = Modifier,
    size: VidzyAvatarSize = VidzyAvatarSize.Giant,
    imageUrl: String? = null,
    @DrawableRes imageRes: Int? = null,
    @DrawableRes placeholderRes: Int = R.drawable.ic_placeholder_avatar_core_version,
    contentDescription: String? = null,
    borderWidth: Dp = 2.dp,
    containerBrush: Brush? = null,
) {
    val imageModel = imageUrl ?: imageRes ?: placeholderRes
    val backgroundBrush = containerBrush ?: SolidColor(VidzyTheme.colors.surfaceCard)

    Box(
        modifier =
            modifier
                .size(size.containerSize)
                .clip(CircleShape)
                .background(backgroundBrush)
                .border(
                    width = borderWidth,
                    color = VidzyTheme.colors.borderDivider,
                    shape = CircleShape,
                ),
        contentAlignment = Alignment.Center,
    ) {
        SubcomposeAsyncImage(
            model = imageModel,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            loading = {
                Image(
                    painter = painterResource(placeholderRes),
                    contentDescription = contentDescription,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .shimmer(),
                    contentScale = ContentScale.Crop,
                )
            },
            error = {
                Image(
                    painter = painterResource(placeholderRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            },
            success = {
                SubcomposeAsyncImageContent()
            },
        )
    }
}

private val VidzyAvatarSize.containerSize: Dp
    get() =
        when (this) {
            VidzyAvatarSize.Giant -> 96.dp
            VidzyAvatarSize.Large -> 64.dp
            VidzyAvatarSize.Medium -> 48.dp
            VidzyAvatarSize.Small -> 32.dp
            VidzyAvatarSize.Tiny -> 24.dp
        }

@Preview(name = "Vidzy Avatar - Light", showBackground = true, widthDp = 438, heightDp = 338)
@Composable
private fun VidzyAvatarLightPreview() {
    ProvideVidzyTheme {
        Box(modifier = Modifier
            .background(VidzyTheme.colors.surfaceBackground)
            .padding(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VidzyAvatarSize.entries.forEach { avatarSize ->
                        VidzyAvatar(size = avatarSize, contentDescription = null)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VidzyAvatarSize.entries.forEach { avatarSize ->
                        VidzyAvatar(
                            size = avatarSize,
                            imageRes = R.drawable.ic_placeholder_avatar_core_version,
                            contentDescription = null,
                        )
                    }
                }
            }
        }
    }
}

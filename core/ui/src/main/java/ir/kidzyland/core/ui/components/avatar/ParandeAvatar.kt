package ir.kidzyland.core.ui.components.avatar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeAvatarSize(
    internal val diameter: Dp,
    internal val imageInset: Dp,
) {
    Giant(64.dp, 3.dp),
    Large(48.dp, 2.dp),
    Medium(40.dp, 2.dp),
    Small(32.dp, 1.dp),
}

@Composable
fun ParandeAvatar(
    modifier: Modifier = Modifier,
    imageModel: Any? = null,
    size: ParandeAvatarSize = ParandeAvatarSize.Medium,
) {
    val isInspection = LocalInspectionMode.current

    Box(modifier = modifier.size(size.diameter).clip(CircleShape)) {
        if (imageModel == null || imageModel is String && imageModel.isBlank()) {
            AvatarPlaceholder(size = size)
        } else {
            SubcomposeAsyncImage(
                model = imageModel,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {
                    AvatarPlaceholder(
                        size = size,
                        modifier = if (isInspection) Modifier else Modifier.shimmer(),
                    )
                },
                error = { AvatarPlaceholder(size = size) },
                success = {
                    SubcomposeAsyncImageContent(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(ParandeTheme.colors.borderDivider, CircleShape)
                                .padding(size.imageInset)
                                .clip(CircleShape),
                    )
                },
            )
        }
    }
}

@Composable
private fun AvatarPlaceholder(
    size: ParandeAvatarSize,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(R.drawable.ic_parande_avatar_placeholder),
        contentDescription = null,
        colorFilter = ColorFilter.tint(ParandeTheme.colors.tertiaryContainer),
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    brush =
                        Brush.verticalGradient(
                            listOf(ParandeTheme.colors.surfaceDim, ParandeTheme.colors.brandPrimary),
                        ),
                    shape = CircleShape,
                )
                .border(size.diameter / 32, ParandeTheme.colors.borderDivider, CircleShape)
                .padding(size.diameter / 8),
    )
}

@Preview(showBackground = true, widthDp = 208, heightDp = 272)
@Composable
private fun ParandeAvatarPreview() {
    ProvideParandeTheme {
        Column(
            modifier = Modifier.background(ParandeTheme.colors.surfaceCard).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeAvatarSize.entries.forEach { size ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ParandeAvatar(
                        imageModel = R.drawable.ic_placeholder_avatar_core_version,
                        size = size,
                    )
                    ParandeAvatar(size = size)
                }
            }
        }
    }
}

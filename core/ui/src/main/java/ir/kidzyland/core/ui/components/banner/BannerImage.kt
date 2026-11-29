package ir.kidzyland.core.ui.components.banner

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
fun BannerImage(
    imageUrl: String?,
    link: String?,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onError: (() -> Unit)? = null,
    @DrawableRes fallbackImage: Int? = null,
) {
    val isInspection = LocalInspectionMode.current
    val placeholderColor = ParandeTheme.colors.surface
    SubcomposeAsyncImage(
        model = imageUrl?.takeIf(String::isNotBlank) ?: fallbackImage,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(topEnd = 12.dp, topStart = 12.dp))
            .condition(link != null) {
                clickable(role = Role.Button, onClick = { link?.let(onLinkClick) })
            },
        onError = {
            if (!isInspection) {
                onError?.invoke()
            }
        },
        loading = {
            Box(
                Modifier.fillMaxSize()
                    .condition(!isInspection) { shimmer() }
                    .background(placeholderColor),
            )
        },
        error = {
            if (fallbackImage != null) {
                Image(
                    painter = painterResource(fallbackImage),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(Modifier.fillMaxSize().background(placeholderColor))
            }
        },
    )
}

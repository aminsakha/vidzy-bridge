package ir.kidzyland.story.feature.banner.component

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.Banner

@Composable
internal fun BannerImage(
    banner: Banner,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val link = banner.link
    val isInspection = LocalInspectionMode.current
    val placeholderColor = ParandeTheme.colors.surface
    SubcomposeAsyncImage(
        model = banner.imageUrl,
        contentDescription = banner.name.ifBlank { null },
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(12.dp))
            .condition(link != null) {
                clickable(role = Role.Button, onClick = { link?.let(onLinkClick) })
            },
        loading = {
            Box(
                Modifier.fillMaxSize()
                    .condition(!isInspection) { shimmer() }
                    .background(placeholderColor),
            )
        },
        error = { Box(Modifier.fillMaxSize().background(placeholderColor)) },
    )
}

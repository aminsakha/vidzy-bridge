package ir.kidzyland.story.feature.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
internal fun PlayerGalleryImage(imageUrl: String, title: String) {
    val isInspection = LocalInspectionMode.current
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = title,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                Modifier.fillMaxSize().condition(!isInspection) { shimmer() }
                    .background(ParandeTheme.colors.primaryContainer),
            )
        },
        success = {
            SubcomposeAsyncImageContent(modifier = Modifier.graphicsLayer { alpha = 0.8f })
        },
        error = {
            Box(Modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground))
        },
    )
}

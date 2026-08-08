package ir.vidzy.app.feature.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.valentinilk.shimmer.shimmer
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.createImageUrl

@Composable
internal fun HomeImage(
    imageHash: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val model =
        ImageRequest.Builder(LocalContext.current)
            .data(
                imageHash
                    ?.takeIf { it.isNotBlank() }
                    ?.let(::createImageUrl)
                    ?: R.drawable.ic_image_placeholder,
            )
            .crossfade(250)
            .build()

    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            Image(
                painter = painterResource(R.drawable.ic_image_placeholder),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize().shimmer(),
                contentScale = contentScale,
            )
        },
        error = {
            Image(
                painter = painterResource(R.drawable.ic_image_placeholder),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
        },
        success = {
            SubcomposeAsyncImageContent()
        },
    )
}

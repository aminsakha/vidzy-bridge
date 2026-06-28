package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.createImageUrl

@Composable
internal fun ProfileAvatar(
    imageHash: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = imageHash.toImageModel(),
        contentDescription = contentDescription,
        modifier = modifier.clip(CircleShape),
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.mipmap.ic_default_avatar),
        fallback = painterResource(R.mipmap.ic_default_avatar),
        error = painterResource(R.mipmap.ic_default_avatar),
    )
}

@Composable
internal fun VideoThumbnailImage(
    imageHash: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = imageHash.toImageModel(),
        contentDescription = contentDescription,
        modifier = modifier.clip(RoundedCornerShape(4.dp)),
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.drawable.ic_image_placeholder),
        fallback = painterResource(R.drawable.ic_image_placeholder),
        error = painterResource(R.drawable.ic_image_placeholder),
    )
}

private fun String?.toImageModel(): String? =
    takeUnless { it.isNullOrBlank() }?.let(::createImageUrl)

package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.model.Video

@Composable
internal fun FavouritesSection(
    areFavouritesLoading: Boolean,
    favourites: List<Video>,
    onMoreFavouritesClick: () -> Unit,
    onFavouriteClick: (Video) -> Unit,
    onRemoveFavouriteClick: (Video) -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(273.dp)
                .shadow(4.dp, shape = shape, clip = false)
                .clip(shape)
                .background(VidzyTheme.colors.primaryContainer)
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.profile_favourites_title),
                    style =
                        VidzyTheme.typography.titleMedium.copy(
                            color = VidzyTheme.colors.textBrand,
                            fontWeight = FontWeight.Medium,
                        ),
                )

                if (favourites.size > 2) {
                    Row(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onMoreFavouritesClick)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.activity_profile_more_item),
                            style =
                                VidzyTheme.typography.caption.copy(
                                    color = VidzyTheme.colors.textBrand,
                                ),
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_more_items_purple),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Crossfade(
                targetState =
                    getFavouritesContentState(
                        isLoading = areFavouritesLoading,
                        favourites = favourites,
                    ),
                modifier = Modifier.weight(1f),
                label = "ProfileFavouritesState",
            ) { favouritesContentState ->
                when (favouritesContentState) {
                    FavouritesContentState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            VidzyLoadingIndicator(
                                isLoading = true,
                                color = VidzyTheme.colors.brandPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    FavouritesContentState.Empty -> EmptyFavouritesContent()

                    FavouritesContentState.Data -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false,
                        ) {
                            items(
                                items = favourites.take(3),
                                key = { video -> video.entityId },
                            ) { video ->
                                FavouriteVideoRow(
                                    video = video,
                                    modifier = Modifier.animateItem(),
                                    onClick = { onFavouriteClick(video) },
                                    onRemoveClick = { onRemoveFavouriteClick(video) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class FavouritesContentState {
    Loading,
    Empty,
    Data,
}

private fun getFavouritesContentState(
    isLoading: Boolean,
    favourites: List<Video>,
) =
    when {
        isLoading -> FavouritesContentState.Loading
        favourites.isEmpty() -> FavouritesContentState.Empty
        else -> FavouritesContentState.Data
    }

@Composable
private fun EmptyFavouritesContent() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(204.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.bg_no_favourites),
            contentDescription = null,
            modifier = Modifier.size(140.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.profile_favourites_empty_description),
            style =
                VidzyTheme.typography.paragraphSmall.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
        )
    }
}

@Composable
private fun FavouriteVideoRow(
    video: Video,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    val thumbnailShape = RoundedCornerShape(4.dp)
    val thumbnailModel = video.thumbnail.toProfileImageUrl()

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(2.dp, shape = shape, clip = false)
                .clip(shape)
                .background(VidzyTheme.colors.onSurfaceBackground)
                .border(1.dp, VidzyTheme.colors.borderVariant, shape)
                .clickable(onClick = onClick),
    ) {
        Box(
            modifier =
                Modifier
                    .size(148.dp)
                    .align(Alignment.CenterEnd)
                    .absoluteOffset(x = (-51).dp)
                    .background(VidzyTheme.colors.secondaryContainer, CircleShape)
        )

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SubcomposeAsyncImage(
                model = thumbnailModel,
                contentDescription = video.name,
                modifier =
                    Modifier
                        .size(56.dp)
                        .clip(thumbnailShape),
                contentScale = ContentScale.Crop,
                loading = {
                    Image(
                        painter = painterResource(R.drawable.ic_image_placeholder),
                        contentDescription = video.name,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .shimmer(),
                        contentScale = ContentScale.Crop,
                    )
                },
                error = {
                    Image(
                        painter = painterResource(R.drawable.ic_image_placeholder),
                        contentDescription = video.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                },
                success = {
                    SubcomposeAsyncImageContent()
                },
            )

            Text(
                modifier = Modifier.weight(1f),
                text = video.name,
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Medium,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemoveClick),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_delete_download),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

private fun String?.toProfileImageUrl(): String? =
    takeUnless { it.isNullOrBlank() }?.let(::createImageUrl)

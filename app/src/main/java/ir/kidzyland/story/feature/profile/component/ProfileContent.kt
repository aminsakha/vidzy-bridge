package ir.kidzyland.story.feature.profile.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.error.ParandeSectionError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.progress.ParandeProgress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.profile.ProfileContract.Action
import ir.kidzyland.story.feature.profile.ProfileContract.State
import kotlinx.coroutines.flow.first

@Composable
internal fun ProfileContent(state: State, onAction: (Action) -> Unit) {
    AnimatedContent(
        targetState = state.lastListenedStories,
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = {
            (fadeIn(tween(220)) togetherWith fadeOut(tween(220))) using
                    SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
        },
        label = "ContinueListening",
    ) { stories ->
        Box(Modifier.fillMaxWidth()) {
            if (stories == null) {
                Box(
                    Modifier
                        .padding(bottom = 16.dp)
                        .fillMaxWidth()
                        .height(87.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .shimmer()
                        .background(ParandeTheme.colors.surfaceContainer),
                )
            } else {
                stories.firstOrNull()?.let { story ->
                    Box(Modifier.padding(bottom = 16.dp)) {
                        ContinueListeningCard(story) {
                            onAction(Action.PlayClicked(story.storyId, story.playbackPositionMs))
                        }
                    }
                }
            }
        }
    }

    DownloadedStories(state.downloadedStories, state.hasDownloadsError, onAction)
    Spacer(Modifier.height(16.dp))
    FavoriteStories(state.favoriteStories, state.hasFavoritesError, onAction)
}

@Composable
private fun DownloadedStories(
    downloads: List<DownloadEntry>?,
    hasError: Boolean,
    onAction: (Action) -> Unit,
) {
    ProfileList(
        items = downloads,
        hasError = hasError,
        title = stringResource(R.string.profile_downloads),
        emptyTitle = stringResource(R.string.profile_downloads_empty),
        emptyHint = stringResource(R.string.profile_downloads_empty_hint),
        onMore = { onAction(Action.DownloadsClicked) },
        onRetry = { onAction(Action.RetryDownloads) },
        itemKey = { it.id },
    ) { item ->
        val queuedOrActive = item.status == Status.Queued || item.status == Status.Downloading
        val subtitle = when (item.status) {
            Status.Queued -> stringResource(R.string.downloads_queued)
            Status.Downloading -> stringResource(R.string.foreground_is_downloading)
            Status.Paused -> stringResource(R.string.downloads_paused)
            Status.Failed -> stringResource(R.string.profile_download_failed)
            Status.Completed -> item.episode
        }
        ProfileListItem(
            title = item.title.orEmpty(),
            imageUrl = item.thumbnailUrl,
            subtitle = subtitle,
            progress = item.progress?.takeIf { queuedOrActive }?.div(100f),
            actionIcon = when (item.status) {
                Status.Queued, Status.Downloading -> R.drawable.ic_player_pause
                Status.Failed -> ir.kidzyland.core.ui.R.drawable.ic_parande_retry
                else -> R.drawable.ic_player_play
            },
            actionDescription = stringResource(
                when (item.status) {
                    Status.Queued, Status.Downloading -> R.string.downloads_pause
                    Status.Paused -> R.string.downloads_resume
                    Status.Failed -> R.string.downloads_retry
                    Status.Completed -> R.string.player_play
                },
            ),
            onPrimaryAction = {
                when (item.status) {
                    Status.Queued, Status.Downloading -> onAction(Action.PauseDownload(item.id))
                    Status.Paused -> onAction(Action.ResumeDownload(item.id))
                    Status.Failed -> onAction(Action.RetryDownload(item.id))
                    Status.Completed -> item.entityId?.let { onAction(Action.PlayClicked(it)) }
                }
            },
            onRemove = { onAction(Action.RemoveDownload(item.id)) },
        )
    }
}

@Composable
private fun FavoriteStories(
    favorites: List<Story>?,
    hasError: Boolean,
    onAction: (Action) -> Unit
) {
    ProfileList(
        items = favorites,
        hasError = hasError,
        title = stringResource(R.string.profile_favorites),
        emptyTitle = stringResource(R.string.profile_favorites_empty),
        emptyHint = stringResource(R.string.profile_favorites_empty_hint),
        onMore = { onAction(Action.FavoritesClicked) },
        onRetry = { onAction(Action.RetryFavorites) },
        itemKey = { it.id },
    ) { item ->
        ProfileListItem(
            title = item.title,
            imageUrl = item.imageUrl,
            subtitle = item.episode,
            onPrimaryAction = { onAction(Action.PlayClicked(item.entityId)) },
            onRemove = { onAction(Action.RemoveFavorite(item.id)) },
        )
    }
}

@Composable
private fun ContinueListeningCard(story: LastListenedStory, onPlayClick: () -> Unit) {
    ProfileSurface(ParandeTheme.colors.surfaceContainer) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Thumbnail(story.imageUrl)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.profile_continue_title, story.title),
                            color = ParandeTheme.colors.textBrand,
                            style = ParandeTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            stringResource(R.string.profile_continue_subtitle),
                            color = ParandeTheme.colors.textBrand,
                            style = ParandeTheme.typography.bodyMedium,
                        )
                    }
                    val play = stringResource(R.string.player_play)
                    ParandeIconButton(
                        R.drawable.ic_player_play,
                        onPlayClick,
                        size = ParandeButtonSize.Small,
                        modifier = Modifier.semantics { contentDescription = play },
                    )
                }
                ParandeProgress(story.progress, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun <T : Any> ProfileList(
    items: List<T>?,
    hasError: Boolean,
    title: String,
    emptyTitle: String,
    emptyHint: String,
    onMore: () -> Unit,
    onRetry: () -> Unit,
    itemKey: (T) -> Any,
    row: @Composable (T) -> Unit,
) {
    ProfileSurface(ParandeTheme.colors.surface) {
        AnimatedContent(
            targetState = hasError to items,
            modifier = Modifier.fillMaxWidth(),
            contentKey = { (error, entries) ->
                when {
                    error -> "error"
                    entries == null -> "loading"
                    entries.isEmpty() -> "empty"
                    else -> "loaded"
                }
            },
            transitionSpec = {
                (fadeIn(tween(220)) togetherWith fadeOut(tween(220))) using
                        SizeTransform(sizeAnimationSpec = { _, _ -> tween(220) })
            },
            label = "ProfileList",
        ) { (showError, visibleItems) ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(
                    if (!showError && !visibleItems.isNullOrEmpty()) 0.dp else 8.dp,
                ),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 34.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        Box(
                            Modifier
                                .size(46.dp, 28.dp)
                                .rotate(-8f)
                                .background(
                                    ParandeTheme.colors.surfaceCard,
                                    RoundedCornerShape(10.dp)
                                ),
                        )
                        Text(
                            title,
                            Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 12.dp),
                            color = ParandeTheme.colors.textOnSurface,
                            style = ParandeTheme.typography.titleMedium,
                        )
                    }
                    if (visibleItems != null && visibleItems.size >= 3) {
                        val description = stringResource(R.string.profile_more, title)
                        ParandeIconButton(
                            icon = R.drawable.ic_profile_more,
                            onClick = onMore,
                            size = ParandeButtonSize.Tiny,
                            style = ParandeButtonStyle.Outline,
                            iconGlyphSize = 20.dp,
                            modifier = Modifier.semantics { contentDescription = description },
                        )
                    }
                }
                when {
                    showError -> ParandeSectionError(onRetryClick = onRetry)
                    visibleItems == null -> Box(
                        Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                        contentAlignment = Alignment.Center,
                    ) { ParandeLoadingIndicator() }

                    visibleItems.isEmpty() -> Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 174.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                emptyTitle,
                                textAlign = TextAlign.Center,
                                color = ParandeTheme.colors.textBrand,
                                style = ParandeTheme.typography.bodyMedium,
                            )
                            Text(
                                emptyHint,
                                textAlign = TextAlign.Center,
                                color = ParandeTheme.colors.textBrand,
                                style = ParandeTheme.typography.caption,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Image(
                            painterResource(R.drawable.empty),
                            contentDescription = null,
                            modifier = Modifier.size(width = 156.dp, height = 105.dp),
                        )
                    }

                    else -> AnimatedProfileRows(visibleItems.take(3), itemKey, row)
                }
            }
        }
    }
}

@Composable
private fun <T : Any> AnimatedProfileRows(
    items: List<T>,
    itemKey: (T) -> Any,
    row: @Composable (T) -> Unit,
) {
    val itemsById = items.associateBy(itemKey)
    val rows = remember {
        mutableStateListOf(*itemsById.keys.map { it to MutableTransitionState(true) }
            .toTypedArray())
    }
    SideEffect {
        val previous = rows.toList()
        val updated = itemsById.keys.map { id ->
            previous.firstOrNull { it.first == id } ?: (id to MutableTransitionState(false))
        }.toMutableList()
        // Keep exiting rows in their previous slots until their shrink animation finishes.
        previous.forEachIndexed { index, entry ->
            if (entry.first !in itemsById) updated.add(index.coerceAtMost(updated.size), entry)
        }
        if (previous != updated) {
            rows.clear()
            rows.addAll(updated)
        }
    }
    rows.forEach { entry ->
        val (id, visibility) = entry
        key(id) {
            val item = itemsById[id]
            var lastItem by remember { mutableStateOf(item) }
            SideEffect { if (item != null) lastItem = item }
            LaunchedEffect(item != null) {
                visibility.targetState = item != null
                if (item == null) {
                    snapshotFlow { visibility.isIdle && !visibility.currentState }.first { it }
                    rows.remove(entry)
                }
            }
            AnimatedVisibility(
                visibleState = visibility,
                enter = fadeIn(tween(220)) + expandVertically(
                    tween(220),
                    expandFrom = Alignment.Top
                ),
                exit = fadeOut(tween(220)) + shrinkVertically(
                    tween(220),
                    shrinkTowards = Alignment.Top
                ),
            ) {
                (item ?: lastItem)?.let { Box(Modifier.padding(top = 8.dp)) { row(it) } }
            }
        }
    }
}

@Composable
private fun ProfileListItem(
    title: String,
    imageUrl: String?,
    subtitle: String?,
    onPrimaryAction: () -> Unit,
    onRemove: () -> Unit,
    progress: Float? = null,
    actionIcon: Int = R.drawable.ic_player_play,
    actionDescription: String = stringResource(R.string.player_play),
) {
    ProfileSurface(
        ParandeTheme.colors.surfaceCard,
        radius = 12.dp,
        border = ParandeTheme.colors.borderDefault
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                    onPrimaryAction()
                }
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Thumbnail(imageUrl)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    title,
                    color = ParandeTheme.colors.textOnSurface,
                    style = ParandeTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        color = ParandeTheme.colors.textOnSurface,
                        style = ParandeTheme.typography.bodyMedium
                    )
                }
                progress?.let { ParandeProgress(it, modifier = Modifier.fillMaxWidth()) }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    val remove = stringResource(R.string.downloads_delete)
                    ParandeIconButton(
                        actionIcon,
                        onPrimaryAction,
                        size = ParandeButtonSize.Small,
                        modifier = Modifier.semantics { contentDescription = actionDescription },
                    )
                    ParandeIconButton(
                        R.drawable.ic_challenge_file_trash,
                        onRemove,
                        size = ParandeButtonSize.Small,
                        color = ParandeButtonColor.Secondary,
                        iconGlyphSize = 24.dp,
                        modifier = Modifier.semantics { contentDescription = remove },
                    )
                }
            }
        }
    }
}

@Composable
private fun Thumbnail(url: String?) {
    val placeholderColor = ParandeTheme.colors.surface
    Box(
        Modifier
            .size(69.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(placeholderColor)
    ) {
        if (LocalInspectionMode.current) {
            Image(
                painter = painterResource(R.drawable.category_image_fallback),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else if (!url.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                loading = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .shimmer()
                            .background(placeholderColor)
                    )
                },
                error = {},
            )
        }
    }
}

@Composable
internal fun ProfileSurface(
    color: Color,
    modifier: Modifier = Modifier,
    radius: Dp = 10.dp,
    border: Color = ParandeTheme.colors.borderVariant,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier
            .fillMaxWidth()
            .background(border, shape)
            .padding(bottom = 2.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(color, shape)
                .border(1.dp, border, shape)
        ) {
            content()
        }
    }
}

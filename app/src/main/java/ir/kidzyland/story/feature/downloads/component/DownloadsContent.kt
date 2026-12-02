package ir.kidzyland.story.feature.downloads.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.progress.ParandeProgress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.downloads.DownloadsContract.Action
import ir.kidzyland.story.feature.downloads.DownloadsContract.State

@Composable
internal fun DownloadsContent(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.isLoading -> ParandeLoadingIndicator(Modifier.size(48.dp), showContainer = true)
            state.hasError && state.items.isEmpty() ->
                ParandeFullScreenError(onRetryClick = { onAction(Action.RefreshClicked) })

            state.items.isEmpty() -> Text(
                text = stringResource(R.string.downloads_empty),
                modifier = Modifier.padding(24.dp),
                style = ParandeTheme.typography.bodyLarge,
                color = ParandeTheme.colors.textOnSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.hasError) {
                    item {
                        ParandeButton(
                            text = stringResource(R.string.downloads_refresh_failed),
                            onClick = { onAction(Action.RefreshClicked) },
                        )
                    }
                }
                items(state.items, key = DownloadEntry::id) { item ->
                    DownloadCard(
                        Modifier.animateItem(),
                        item,
                        item.id in state.busyIds || state.hasError,
                        onAction
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadCard(
    modifier: Modifier = Modifier,
    item: DownloadEntry,
    busy: Boolean,
    onAction: (Action) -> Unit
) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.borderDefault, shape)
            .padding(bottom = 2.dp)
            .background(colors.surfaceCard, shape)
            .border(1.dp, colors.borderDefault, shape)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 70.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(69.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surface),
            )
            Column(
                Modifier
                    .animateContentSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    item.title?.takeIf(String::isNotBlank)
                        ?: stringResource(R.string.downloads_untitled),
                    style = ParandeTheme.typography.bodyMedium,
                    color = colors.textOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                item.episode?.let {
                    Text(
                        it,
                        style = ParandeTheme.typography.bodyMedium,
                        color = colors.textOnSurface
                    )
                }
                when (item.status) {
                    Status.Queued -> DownloadStatus(R.string.downloads_queued)
                    Status.Paused -> {
                        DownloadStatus(R.string.downloads_paused)
                        item.progress?.let { ParandeProgress(it / 100f, Modifier.fillMaxWidth()) }
                    }

                    Status.Downloading -> {
                        val progress = item.progress
                        if (progress == null) {
                            LinearProgressIndicator(
                                Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = colors.brandPrimary,
                                trackColor = colors.primaryContainer,
                            )
                        } else ParandeProgress(progress / 100f, Modifier.fillMaxWidth())
                    }

                    Status.Completed, Status.Failed -> Unit
                }
            }
            Row(
                Modifier.align(Alignment.Bottom),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (item.status) {
                    Status.Completed -> DownloadIcon(
                        R.drawable.ic_player_play,
                        R.string.downloads_play,
                        enabled = !busy && item.entityId != null
                    ) {
                        onAction(Action.PlayClicked(item.id))
                    }

                    Status.Queued, Status.Downloading -> DownloadIcon(
                        R.drawable.ic_player_pause,
                        R.string.downloads_pause,
                        enabled = !busy
                    ) {
                        onAction(Action.PauseClicked(item.id))
                    }

                    Status.Paused -> DownloadIcon(
                        R.drawable.ic_player_play,
                        R.string.downloads_resume,
                        enabled = !busy && item.entityId != null
                    ) {
                        onAction(Action.ResumeClicked(item.id))
                    }

                    Status.Failed -> DownloadIcon(
                        R.drawable.ic_parande_retry,
                        R.string.downloads_retry,
                        ParandeButtonColor.Error,
                        !busy && item.entityId != null
                    ) {
                        onAction(Action.RetryClicked(item.id))
                    }
                }
                val deleteDescription = stringResource(R.string.downloads_delete)
                ParandeIconButton(
                    icon = R.drawable.ic_challenge_file_trash,
                    onClick = { onAction(Action.DeleteClicked(item.id)) },
                    modifier = Modifier.semantics { contentDescription = deleteDescription },
                    color = ParandeButtonColor.Secondary,
                    size = ParandeButtonSize.Small,
                    enabled = !busy,
                    iconGlyphSize = 24.dp,
                )
            }
        }
        if (item.status == Status.Failed) {
            Text(
                stringResource(R.string.downloads_item_failed),
                style = ParandeTheme.typography.caption,
                color = colors.error,
            )
        }
    }
}

@Composable
private fun DownloadStatus(label: Int) {
    Text(
        stringResource(label),
        style = ParandeTheme.typography.caption,
        color = ParandeTheme.colors.textBrand,
    )
}

@Composable
private fun DownloadIcon(
    icon: Int,
    label: Int,
    color: ParandeButtonColor = ParandeButtonColor.Primary,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val description = stringResource(label)
    ParandeIconButton(
        icon = icon,
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = description },
        color = color,
        size = ParandeButtonSize.Small,
        enabled = enabled,
    )
}

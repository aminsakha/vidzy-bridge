package ir.kidzyland.story.feature.player.component

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.chip.ParandeChip
import ir.kidzyland.core.ui.components.chip.ParandeChipSize
import ir.kidzyland.core.ui.components.rating.ParandeRatingStar
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
internal fun PlayerDetailsCard(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val details = state.details ?: return
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier.animateContentSize().clip(shape).background(colors.surface)
            .border(1.dp, colors.borderDefault, shape),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = details.title,
                modifier = Modifier.fillMaxWidth(),
                style = ParandeTheme.typography.titleLarge,
                color = colors.textOnSurface,
                textAlign = TextAlign.Right,
            )
            details.episode?.let { episode ->
                Spacer(Modifier.height(2.dp))
                Text(episode, style = ParandeTheme.typography.bodyLarge, color = colors.textOnSurface)
            }
            details.durationMinutes?.let { minutes ->
                val formattedMinutes = remember(minutes) { String.format(Locale.forLanguageTag("fa"), "%d", minutes) }
                Spacer(Modifier.height(16.dp))
                ParandeChip(
                    text = stringResource(R.string.player_duration_badge, formattedMinutes),
                    size = ParandeChipSize.Small,
                )
            }
            details.description?.let { description ->
                Spacer(Modifier.height(16.dp))
                PlayerDescription(description, state.isDescriptionExpanded) {
                    onAction(PlayerContract.Action.DescriptionToggleClicked)
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (details.rating.isFinite() && details.rating > 0f) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ParandeRatingStar(rating = details.rating, modifier = Modifier.size(24.dp))
                        Text(
                            text = stringResource(R.string.player_rating, details.rating, details.ratingCount),
                            style = ParandeTheme.typography.bodyLarge,
                            color = colors.textBrand,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerFavoriteButton(
                        isFavorite = details.isFavorite,
                        onClick = { onAction(PlayerContract.Action.FavoriteClicked) },
                    )
                    val downloadLabel = stringResource(
                            if (state.downloadStatus == Status.Completed) R.string.downloads_title else R.string.player_download
                        )
                    ParandeIconButton(
                        icon = R.drawable.ic_player_download,
                        onClick = { onAction(PlayerContract.Action.DownloadClicked) },
                        loading = state.isDownloadStarting,
                        color = if (state.downloadStatus == Status.Completed) ParandeButtonColor.Success else ParandeButtonColor.Primary,
                        modifier = Modifier.semantics { contentDescription = downloadLabel },
                        style = ParandeButtonStyle.Outline,
                        size = ParandeButtonSize.Small,
                        iconGlyphSize = 24.dp,
                    )
                    val shareLabel = stringResource(R.string.player_share)
                    ParandeIconButton(
                        icon = R.drawable.ic_player_share,
                        onClick = { onAction(PlayerContract.Action.ShareClicked) },
                        modifier = Modifier.semantics { contentDescription = shareLabel },
                        style = ParandeButtonStyle.Outline,
                        color = ParandeButtonColor.Tertiary,
                        size = ParandeButtonSize.Small,
                        iconGlyphSize = 24.dp,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            PlayerSeekbar(state, onAction)
            Spacer(Modifier.height(8.dp))
            PlayerPlaybackButtons(state, onAction, Modifier.align(Alignment.CenterHorizontally))
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(colors.borderDefault))
    }
}

@Composable
private fun PlayerDescription(description: String, expanded: Boolean, onToggle: () -> Unit) {
    var hasOverflow by remember(description) { mutableStateOf(false) }
    Text(
        text = description,
        modifier = Modifier.fillMaxWidth(),
        style = ParandeTheme.typography.labelTiny,
        color = ParandeTheme.colors.textOnSurface,
        textAlign = TextAlign.Right,
        maxLines = if (expanded) Int.MAX_VALUE else 2,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { if (!expanded) hasOverflow = it.hasVisualOverflow },
    )
    if (hasOverflow || expanded) {
        ParandeButton(
            text = stringResource(if (expanded) R.string.player_show_less else R.string.player_show_more),
            onClick = onToggle,
            style = ParandeButtonStyle.Text,
            size = ParandeButtonSize.Tiny,
        )
    }
}

internal fun shareStory(context: Context, storyId: Long, message: UiText) {
    val market = URLEncoder.encode("https://kidzy.land/parandeh", "utf-8")
    val link = "https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=$market" +
        "&redirectUrl=/stories&productId=$storyId&pwaRedirectUrl=/player/$storyId"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message.asString(context) + "\r\n" + link)
    }
    context.startActivity(Intent.createChooser(intent, UiText.StringResource(R.string.share_menu_title).asString(context)))
}

@Composable
internal fun PlayerFavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ParandeButtonSize = ParandeButtonSize.Small,
) {
    var previousFavorite by remember { mutableStateOf(isFavorite) }
    val buttonScale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    val burstTime = remember { Animatable(HEART_BURST_DURATION_MS.toFloat()) }
    var hearts by remember { mutableStateOf(emptyList<Offset>()) }
    val colors = ParandeTheme.colors
    val favoriteLabel = stringResource(
        if (isFavorite) R.string.player_unfavorite else R.string.player_favorite
    )
    val heartPath = remember {
        Path().apply {
            moveTo(0f, 5f)
            cubicTo(-2f, 3f, -6f, 0f, -6f, -3f)
            cubicTo(-6f, -7f, -2f, -8f, 0f, -5f)
            cubicTo(2f, -8f, 6f, -7f, 6f, -3f)
            cubicTo(6f, 0f, 2f, 3f, 0f, 5f)
            close()
        }
    }

    LaunchedEffect(isFavorite) {
        if (isFavorite == previousFavorite) return@LaunchedEffect
        previousFavorite = isFavorite
        launch {
            buttonScale.animateTo(0.9f, tween(70, easing = FastOutSlowInEasing))
            buttonScale.animateTo(
                if (isFavorite) 1.14f else 1.04f,
                tween(110, easing = FastOutSlowInEasing),
            )
            buttonScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            )
        }
        launch {
            rotation.animateTo(if (isFavorite) -6f else 6f, tween(100))
            rotation.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium))
        }
        hearts = emptyList()
        if (!isFavorite) return@LaunchedEffect
        hearts = List(HEART_COUNT) {
            val angle = Math.toRadians(Random.nextDouble(-90.0, 180.0))
            val radius = Random.nextDouble(100.0, 500.0).toFloat() * 0.08f
            Offset(radius * cos(angle).toFloat(), -radius * sin(angle).toFloat() - 32f)
        }
        burstTime.snapTo(0f)
        burstTime.animateTo(
            HEART_BURST_DURATION_MS.toFloat(),
            tween(HEART_BURST_DURATION_MS, easing = LinearEasing),
        )
        hearts = emptyList()
    }

    Box(modifier = modifier) {
        ParandeIconButton(
            icon = R.drawable.ic_player_favorite,
            onClick = onClick,
            modifier = Modifier
                .semantics {
                    contentDescription = favoriteLabel
                    selected = isFavorite
                }
                .graphicsLayer {
                    scaleX = buttonScale.value
                    scaleY = buttonScale.value
                    rotationZ = rotation.value
                },
            style = if (isFavorite) ParandeButtonStyle.Filled else ParandeButtonStyle.Outline,
            color = ParandeButtonColor.Secondary,
            size = size,
            iconGlyphSize = if (size == ParandeButtonSize.Tiny) 20.dp else 24.dp,
        )
        Canvas(Modifier.matchParentSize()) {
            if (!isFavorite) return@Canvas
            hearts.forEachIndexed { index, destination ->
                // HeartConfig's delays accumulate: 0, 100, 300, 600, 1000 ms.
                val delayMs = index * (index + 1) / 2 * HEART_DELAY_MS
                val elapsed = burstTime.value - delayMs
                if (elapsed < 0f || elapsed >= HEART_DURATION_MS) return@forEachIndexed
                val progress = elapsed / HEART_DURATION_MS
                val travel = progress
                val alpha = 0.5f * (1f - progress)
                val particleScale = 0.65f + progress * 0.35f
                translate(
                    left = center.x + destination.x.dp.toPx() * travel,
                    top = center.y - 6.dp.toPx() + destination.y.dp.toPx() * travel,
                ) {
                    scale(scale = 1.dp.toPx() * particleScale, pivot = Offset.Zero) {
                        drawPath(heartPath, colors.brandSecondary, alpha = alpha)
                        drawPath(heartPath, colors.borderDefault, alpha = alpha, style = Stroke(width = 1f))
                    }
                }
            }
        }
    }
}

private const val HEART_COUNT = 5
private const val HEART_DELAY_MS = 100
private const val HEART_DURATION_MS = 1400
private const val HEART_BURST_DURATION_MS = HEART_DURATION_MS + HEART_DELAY_MS * HEART_COUNT * (HEART_COUNT - 1) / 2

@Preview(showBackground = true)
@Composable
private fun PlayerFavoriteButtonPreview() {
    ProvideParandeTheme {
        var isFavorite by remember { mutableStateOf(false) }
        PlayerFavoriteButton(
            isFavorite = isFavorite,
            onClick = { isFavorite = !isFavorite },
            modifier = Modifier.padding(64.dp),
        )
    }
}

package ir.kidzyland.core.ui.components.player

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandePlayerLinearSize(
    val width: Dp,
    val progressWidth: Dp,
) {
    Small(width = 643.dp, progressWidth = 343.dp),
    Medium(width = 768.dp, progressWidth = 470.dp),
    Large(width = 932.dp, progressWidth = 632.dp),
}

@Composable
fun ParandePlayerLinear(
    currentTime: String,
    duration: String,
    modifier: Modifier = Modifier,
    size: ParandePlayerLinearSize = ParandePlayerLinearSize.Medium,
    showBookIcon: Boolean = true,
    onSeekForwardClick: (() -> Unit)? = null,
    onPlayClick: (() -> Unit)? = null,
    onSeekBackwardClick: (() -> Unit)? = null,
    onBookClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.width(size.width),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBookIcon) {
            Image(
                modifier =
                    Modifier
                        .size(56.dp)
                        .clickable(enabled = onBookClick != null) { onBookClick?.invoke() },
                painter = painterResource(R.drawable.ic_parande_player_book),
                contentDescription = null,
            )
        }

        TimeLabel(text = duration)

        PlayerProgress(width = size.progressWidth)

        TimeLabel(text = currentTime)

        PlaybackControls(
            onSeekForwardClick = onSeekForwardClick,
            onPlayClick = onPlayClick,
            onSeekBackwardClick = onSeekBackwardClick,
        )
    }
}

@Composable
private fun PlaybackControls(
    onSeekForwardClick: (() -> Unit)?,
    onPlayClick: (() -> Unit)?,
    onSeekBackwardClick: (() -> Unit)?,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeekControl(
            mirrored = false,
            onClick = onSeekBackwardClick,
        )
        PlayControl(onClick = onPlayClick)
        SeekControl(
            mirrored = true,
            onClick = onSeekForwardClick,
        )
    }
}

@Composable
private fun SeekControl(
    mirrored: Boolean,
    onClick: (() -> Unit)?,
) {
    Box(
        modifier =
            Modifier
                .size(32.dp)
                .clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val strokeWidth = 2.dp.toPx()
            val arrowX = if (mirrored) size.width * 0.72f else size.width * 0.28f
            val arcLeft = size.width * 0.22f
            val arcTop = size.height * 0.12f
            drawArc(
                color = Color.White,
                startAngle = if (mirrored) 210f else -30f,
                sweepAngle = if (mirrored) 245f else -245f,
                useCenter = false,
                topLeft = Offset(arcLeft, arcTop),
                size = Size(size.width * 0.58f, size.height * 0.42f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            val arrowPath =
                Path().apply {
                    if (mirrored) {
                        moveTo(arrowX, size.height * 0.22f)
                        lineTo(arrowX + size.width * 0.16f, size.height * 0.10f)
                        lineTo(arrowX + size.width * 0.09f, size.height * 0.32f)
                    } else {
                        moveTo(arrowX, size.height * 0.22f)
                        lineTo(arrowX - size.width * 0.16f, size.height * 0.10f)
                        lineTo(arrowX - size.width * 0.09f, size.height * 0.32f)
                    }
                    close()
                }
            drawPath(arrowPath, Color.White)
        }

        Text(
            modifier = Modifier.align(Alignment.BottomCenter),
            text = "10",
            style =
                ParandeTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun PlayControl(onClick: (() -> Unit)?) {
    Box(
        modifier =
            Modifier
                .size(32.dp)
                .clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val path =
                Path().apply {
                    moveTo(size.width * 0.22f, size.height * 0.08f)
                    lineTo(size.width * 0.22f, size.height * 0.92f)
                    lineTo(size.width * 0.88f, size.height * 0.5f)
                    close()
                }
            drawPath(path, Color.White)
        }
    }
}

@Composable
private fun TimeLabel(text: String) {
    Text(
        text = text,
        style =
            ParandeTheme.typography.labelLarge.copy(
                color = Color.White,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
            ),
        maxLines = 1,
    )
}

@Composable
private fun PlayerProgress(width: Dp) {
    // Media timelines remain left-to-right so elapsed/progress geometry does not mirror in RTL UI.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier =
                Modifier
                    .width(width)
                    .height(16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier =
                    Modifier
                        .width(width)
                        .height(8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ParandeTheme.colors.brandSecondary)
            )
            Box(
                modifier =
                    Modifier
                        .width(80.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(Color.White)
            )
            Box(
                modifier =
                    Modifier
                        .padding(start = 64.dp)
                        .width(34.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(ParandeTheme.colors.secondaryContainer)
            )
            Box(
                modifier =
                    Modifier
                        .padding(start = 61.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color.White)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 980, heightDp = 190)
@Composable
private fun ParandePlayerLinearLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ParandePlayerLinear(
                currentTime = "1:20",
                duration = "1:20",
                size = ParandePlayerLinearSize.Small,
            )
            ParandePlayerLinear(
                currentTime = "1:20",
                duration = "1:20",
                size = ParandePlayerLinearSize.Medium,
            )
            ParandePlayerLinear(
                currentTime = "1:20",
                duration = "1:20",
                size = ParandePlayerLinearSize.Large,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 980, heightDp = 190)
@Composable
private fun ParandePlayerLinearDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ParandePlayerLinear(
                currentTime = "1:20",
                duration = "1:20",
                size = ParandePlayerLinearSize.Small,
            )
            ParandePlayerLinear(
                currentTime = "1:20",
                duration = "1:20",
                size = ParandePlayerLinearSize.Medium,
            )
            ParandePlayerLinear(
                currentTime = "1:20",
                duration = "1:20",
                size = ParandePlayerLinearSize.Large,
            )
        }
    }
}

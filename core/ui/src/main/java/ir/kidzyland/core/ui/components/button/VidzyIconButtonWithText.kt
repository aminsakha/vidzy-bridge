package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyIconActionButtonSize(
    val width: Dp,
    val iconContainerSize: Dp,
    val iconSize: Dp,
    val iconContainerRadius: Dp,
    val contentSpacing: Dp,
) {
    Medium(
        width = 75.dp,
        iconContainerSize = 32.dp,
        iconSize = 32.dp,
        iconContainerRadius = 6.dp,
        contentSpacing = 8.dp,
    );

    val textStyle: TextStyle
        @Composable @ReadOnlyComposable get() = VidzyTheme.typography.labelSmall
}

private enum class VidzyIconActionButtonState {
    Normal,
    Selected,
    Disabled;

    val iconBackground: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Normal,
                Disabled -> Color.Transparent

                Selected -> VidzyTheme.colors.brandPrimary
            }

    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Normal,
                Selected -> VidzyTheme.colors.textOnPrimary

                Disabled -> VidzyTheme.colors.textDisable
            }
}

@Composable
fun VidzyIconButtonWithText(
    text: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: VidzyIconActionButtonSize = VidzyIconActionButtonSize.Medium,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val state =
        when {
            !enabled -> VidzyIconActionButtonState.Disabled
            selected -> VidzyIconActionButtonState.Selected
            else -> VidzyIconActionButtonState.Normal
        }
    val contentColor = state.contentColor

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(
            modifier =
                modifier
                    .width(size.width)
                    .clip(RoundedCornerShape(size.iconContainerRadius))
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onClick,
                    )
                    .padding(vertical = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(size.contentSpacing),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(size.iconContainerSize)
                        .clip(RoundedCornerShape(size.iconContainerRadius))
                        .background(state.iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.size(size.iconSize), contentAlignment = Alignment.Center) {
                    icon()
                }
            }

            Text(
                text = text,
                style = size.textStyle.copy(color = contentColor, textAlign = TextAlign.Center),
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF180930, widthDp = 340, heightDp = 300)
@Composable
private fun VidzyIconActionButtonLightPreview() {
    ProvideVidzyTheme {
        val favoriteIcon: @Composable () -> Unit = {
            val color = LocalContentColor.current

            Canvas(modifier = Modifier.size(24.dp)) {
                val path =
                    Path().apply {
                        moveTo(size.width * 0.5f, size.height * 0.82f)
                        lineTo(size.width * 0.22f, size.height * 0.96f)
                        lineTo(size.width * 0.28f, size.height * 0.63f)
                        lineTo(size.width * 0.04f, size.height * 0.4f)
                        lineTo(size.width * 0.36f, size.height * 0.35f)
                        lineTo(size.width * 0.5f, size.height * 0.06f)
                        lineTo(size.width * 0.64f, size.height * 0.35f)
                        lineTo(size.width * 0.96f, size.height * 0.4f)
                        lineTo(size.width * 0.72f, size.height * 0.63f)
                        lineTo(size.width * 0.78f, size.height * 0.96f)
                        close()
                    }

                drawPath(path = path, color = color)
            }
        }
        val downloadIcon: @Composable () -> Unit = {
            val color = LocalContentColor.current

            Canvas(modifier = Modifier.size(24.dp)) {
                val strokeWidth = 2.3.dp.toPx()
                val centerX = size.width / 2f

                drawLine(
                    color = color,
                    start = Offset(centerX, size.height * 0.12f),
                    end = Offset(centerX, size.height * 0.62f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.32f, size.height * 0.45f),
                    end = Offset(centerX, size.height * 0.64f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.68f, size.height * 0.45f),
                    end = Offset(centerX, size.height * 0.64f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawArc(
                    color = color,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.18f, size.height * 0.52f),
                    size = Size(size.width * 0.64f, size.height * 0.34f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        val shareIcon: @Composable () -> Unit = {
            val color = LocalContentColor.current

            Canvas(modifier = Modifier.size(24.dp)) {
                val strokeWidth = 2.dp.toPx()
                val start = Offset(size.width * 0.26f, size.height * 0.5f)
                val top = Offset(size.width * 0.72f, size.height * 0.22f)
                val bottom = Offset(size.width * 0.72f, size.height * 0.78f)
                val radius = 2.5.dp.toPx()

                drawLine(
                    color = color,
                    start = start,
                    end = top,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = start,
                    end = bottom,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = color, radius = radius, center = start)
                drawCircle(color = color, radius = radius, center = top)
                drawCircle(color = color, radius = radius, center = bottom)
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            listOf("علاقه" to favoriteIcon, "دانلود" to downloadIcon, "اشتراک" to shareIcon)
                .forEach { (text, icon) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VidzyIconButtonWithText(
                            text = text,
                            icon = icon,
                            selected = false,
                            enabled = true,
                            onClick = {},
                        )
                        VidzyIconButtonWithText(
                            text = text,
                            icon = icon,
                            selected = true,
                            enabled = true,
                            onClick = {},
                        )
                        VidzyIconButtonWithText(
                            text = text,
                            icon = icon,
                            selected = false,
                            enabled = false,
                            onClick = {},
                        )
                    }
                }
        }
    }
}

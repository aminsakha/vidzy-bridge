package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyBadgeSize(
    val height: Dp,
    val iconSize: Dp,
) {
    Tiny(
        height = 24.dp,
        iconSize = 20.dp,
    ),
    Small(
        height = 32.dp,
        iconSize = 20.dp,
    ),
    Medium(
        height = 40.dp,
        iconSize = 24.dp,
    );

    val textStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Tiny,
                Small -> VidzyTheme.typography.labelSmall

                Medium -> VidzyTheme.typography.labelMedium
            }
}

enum class VidzyBadgeStyle {
    White,
    Primary,
    Secondary,
    Tonal,
    Text;

    val backgroundColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                White -> VidzyTheme.colors.onSurfaceBackground
                Primary -> VidzyTheme.colors.brandPrimary
                Secondary -> VidzyTheme.colors.brandSecondary
                Tonal -> VidzyTheme.colors.primaryContainer
                Text -> Color.Transparent
            }

    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Primary -> VidzyTheme.colors.textOnPrimary
                White,
                Secondary,
                Tonal,
                Text -> VidzyTheme.colors.textBrand
            }
}

@Composable
fun VidzyBadge(
    text: String,
    modifier: Modifier = Modifier,
    size: VidzyBadgeSize = VidzyBadgeSize.Tiny,
    style: VidzyBadgeStyle = VidzyBadgeStyle.White,
    showLeadingIcon: Boolean = true,
    showTrailingIcon: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val contentColor = style.contentColor

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier =
                modifier
                    .width(117.dp)
                    .height(size.height)
                    .clip(RoundedCornerShape(6.dp))
                    .background(style.backgroundColor)
                    .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showLeadingIcon) {
                Box(
                    modifier = Modifier.size(size.iconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    leadingIcon?.invoke() ?: VidzyBadgeAsteriskIcon()
                }
            }

            Text(
                text = text,
                style =
                    size.textStyle.copy(
                        color = contentColor,
                        textAlign = TextAlign.Center,
                    ),
                maxLines = 1,
            )

            if (showTrailingIcon) {
                Box(
                    modifier = Modifier.size(size.iconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    trailingIcon?.invoke() ?: VidzyBadgeAsteriskIcon()
                }
            }
        }
    }
}

@Composable
private fun VidzyBadgeAsteriskIcon() {
    val color = LocalContentColor.current

    Canvas(modifier = Modifier.size(20.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.32f

        for (angle in listOf(0f, 60f, 120f)) {
            val radians = Math.toRadians(angle.toDouble())
            val dx = kotlin.math.cos(radians).toFloat() * radius
            val dy = kotlin.math.sin(radians).toFloat() * radius
            drawLine(
                color = color,
                start = Offset(center.x - dx, center.y - dy),
                end = Offset(center.x + dx, center.y + dy),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 460, heightDp = 280)
@Composable
private fun VidzyBadgeLightPreview() {
    ProvideVidzyTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VidzyBadgeSize.entries.forEach { size ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    VidzyBadgeStyle.entries.forEach { style ->
                        VidzyBadge(
                            text = "سینمایی‌ها",
                            size = size,
                            style = style,
                        )
                    }
                }
            }
        }
    }
}

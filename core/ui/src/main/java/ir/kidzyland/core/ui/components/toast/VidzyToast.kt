package ir.kidzyland.core.ui.components.toast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyToastSize(
    val width: Dp,
    val height: Dp,
    val iconContainerSize: Dp,
    val iconSize: Dp,
    val iconContainerRadius: Dp,
) {
    Medium(
        width = 328.dp,
        height = 40.dp,
        iconContainerSize = 24.dp,
        iconSize = 20.dp,
        iconContainerRadius = 4.5.dp,
    ),
    Large(
        width = 688.dp,
        height = 48.dp,
        iconContainerSize = 24.dp,
        iconSize = 20.dp,
        iconContainerRadius = 4.5.dp,
    );

    val textStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Medium -> VidzyTheme.typography.labelSmall
                Large -> VidzyTheme.typography.labelMedium
            }
}

enum class VidzyToastState {
    Default,
    Error,
    Success,
    Warning;

    val backgroundColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Default -> VidzyTheme.colors.surfaceCard
                Error -> VidzyTheme.colors.error
                Success -> VidzyTheme.colors.success
                Warning -> VidzyTheme.colors.warning
            }

    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Default,
                Warning -> VidzyTheme.colors.textBrand

                Error -> VidzyTheme.colors.onError
                Success -> VidzyTheme.colors.onSuccess
            }
}

@Composable
fun VidzyToast(
    text: String,
    modifier: Modifier = Modifier,
    size: VidzyToastSize = VidzyToastSize.Medium,
    state: VidzyToastState = VidzyToastState.Default,
    showCloseIcon: Boolean = true,
    onCloseClick: (() -> Unit)? = null,
    closeIcon: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(6.dp)
    val contentColor = state.contentColor

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier =
                modifier
                    .width(size.width)
                    .height(size.height)
                    .shadow(
                        elevation = 4.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.2f),
                        spotColor = Color.Black.copy(alpha = 0.2f),
                    )
                    .clip(shape)
                    .background(state.backgroundColor, shape)
                    .padding(8.dp)
        ) {
            if (showCloseIcon) {
                VidzyToastIconButton(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    size = size,
                    onClick = onCloseClick,
                ) {
                    closeIcon?.invoke() ?: VidzyToastCloseIcon(modifier = Modifier.fillMaxSize())
                }
            }

            Text(
                modifier = Modifier.align(Alignment.Center),
                text = text,
                style = size.textStyle.copy(color = contentColor, textAlign = TextAlign.Center),
                maxLines = 1,
            )

            if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(size.iconContainerSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.size(size.iconSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        leadingIcon()
                    }
                }
            }
        }
    }
}

@Composable
private fun VidzyToastIconButton(
    size: VidzyToastSize,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier =
            modifier
                .size(size.iconContainerSize)
                .clip(RoundedCornerShape(size.iconContainerRadius))
                .clickable(
                    enabled = onClick != null,
                    role = Role.Button,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    onClick?.invoke()
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(size.iconSize), contentAlignment = Alignment.Center) { icon() }
    }
}

@Composable
private fun VidzyToastCloseIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current

    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val inset = size.minDimension * 0.17f

        drawLine(
            color = color,
            start = Offset(inset, inset),
            end = Offset(size.width - inset, size.height - inset),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width - inset, inset),
            end = Offset(inset, size.height - inset),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun VidzyToastStatusIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current

    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (size.minDimension / 2f) - (strokeWidth / 2f)

        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth),
        )
        drawLine(
            color = color,
            start = Offset(center.x, size.height * 0.28f),
            end = Offset(center.x, size.height * 0.58f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = color,
            radius = strokeWidth / 1.4f,
            center = Offset(center.x, size.height * 0.75f),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 1100, heightDp = 300)
@Composable
private fun VidzyToastLightPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            VidzyToastState.entries.forEach { state ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VidzyToast(
                        text = "متن نوشته شده در دراکس",
                        state = state,
                        size = VidzyToastSize.Medium,
                        leadingIcon = { VidzyToastStatusIcon(modifier = Modifier.fillMaxSize()) },
                    )
                    VidzyToast(
                        text = "متن نوشته شده در دراکس",
                        state = state,
                        size = VidzyToastSize.Large,
                        leadingIcon = { VidzyToastStatusIcon(modifier = Modifier.fillMaxSize()) },
                    )
                }
            }
        }
    }
}

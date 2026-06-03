package ir.kidzyland.core.ui.components.chip

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyChipSize(
    val height: Dp,
    val iconContainerSize: Dp,
    val iconSize: Dp,
    val iconContainerRadius: Dp,
    val iconPadding: Dp,
) {
    Tiny(
        height = 24.dp,
        iconContainerSize = 16.dp,
        iconSize = 12.dp,
        iconContainerRadius = 4.dp,
        iconPadding = 2.dp,
    ),
    Small(
        height = 32.dp,
        iconContainerSize = 24.dp,
        iconSize = 24.dp,
        iconContainerRadius = 6.dp,
        iconPadding = 0.dp,
    ),
    Medium(
        height = 40.dp,
        iconContainerSize = 24.dp,
        iconSize = 24.dp,
        iconContainerRadius = 6.dp,
        iconPadding = 0.dp,
    );

    val textStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = VidzyTheme.typography.labelMedium
}

enum class VidzyChipState {
    Default,
    Secondary,
    Active;

    val backgroundColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Secondary -> VidzyTheme.colors.brandSecondary
                Default,
                Active -> VidzyTheme.colors.brandPrimary
            }

    val borderColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Secondary -> VidzyTheme.colors.borderDivider
                Default,
                Active -> VidzyTheme.colors.borderDefault
            }

    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() = VidzyTheme.colors.textOnPrimary
}

@Composable
fun VidzyChip(
    text: String,
    modifier: Modifier = Modifier,
    size: VidzyChipSize = VidzyChipSize.Tiny,
    state: VidzyChipState = VidzyChipState.Default,
    @DrawableRes iconRes: Int? = null,
    icon: (@Composable (Modifier) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(6.dp)
    val contentColor = state.contentColor

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier =
                modifier
                    .height(size.height)
                    .clip(shape)
                    .background(state.backgroundColor, shape)
                    .border(1.dp, state.borderColor, shape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(size.iconContainerSize)
                        .clip(RoundedCornerShape(size.iconContainerRadius))
                        .background(VidzyTheme.colors.surfaceCardContainer),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(size.iconPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    icon?.invoke(Modifier.size(size.iconSize))
                        ?: iconRes?.let { resolvedIconRes ->
                            VidzyChipResourceIcon(
                                iconRes = resolvedIconRes,
                                modifier = Modifier.size(size.iconSize),
                            )
                        }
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

        }
    }
}

@Composable
private fun VidzyChipResourceIcon(
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
) {
    Icon(
        modifier = modifier,
        painter = painterResource(iconRes),
        contentDescription = null,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 400, heightDp = 380)
@Composable
private fun VidzyChipLightPreview() {
    ProvideVidzyTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VidzyChipSize.entries.forEach { size ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    VidzyChipState.entries.forEach { state ->
                        VidzyChip(
                            text = "800",
                            size = size,
                            state = state,
                            iconRes = R.drawable.ic_vidzy_chip_like,
                        )
                    }
                }
            }
            VidzyChip(
                text = "Custom",
                size = VidzyChipSize.Tiny,
                state = VidzyChipState.Active,
                icon = { iconModifier ->
                    Icon(
                        modifier = iconModifier,
                        painter = painterResource(R.drawable.ic_vidzy_chip_dislike),
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

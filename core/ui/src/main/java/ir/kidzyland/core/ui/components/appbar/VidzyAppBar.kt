package ir.kidzyland.core.ui.components.appbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyAppBarSize(
    val width: Dp,
    val height: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
) {
    Medium(
        width = 328.dp,
        height = 40.dp,
        horizontalPadding = 8.dp,
        verticalPadding = 4.dp,
    ),
    Large(
        width = 475.dp,
        height = 64.dp,
        horizontalPadding = 16.dp,
        verticalPadding = 16.dp,
    );

    val titleStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = VidzyTheme.typography.labelMedium
}

@Composable
fun VidzyAppBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: VidzyAppBarSize = VidzyAppBarSize.Medium,
) {
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier =
            modifier
                .width(size.width)
                .size(width = size.width, height = size.height)
                .clip(shape)
                .background(VidzyTheme.colors.surfaceCardContainer, shape),
    ) {
        VidzyAppBarCircle(
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 35.dp),
            color = VidzyTheme.colors.surfaceCard,
        )
        VidzyAppBarCircle(
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 50.dp),
            color = VidzyTheme.colors.surface,
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = size.horizontalPadding,
                        vertical = size.verticalPadding
                    ),
        ) {
            VidzyIconButton(
                modifier = Modifier.align(Alignment.CenterEnd),
                onClick = onBackClick,
                buttonSpec = VidzyButtonSpec.Small,
                style = VidzyButtonStyle.Icon.Elevated,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_vidzy_app_bar_arrow_left),
                        contentDescription = null,
                    )
                },
            )

            Text(
                modifier =
                    Modifier.align(Alignment.CenterStart),
                text = title,
                style =
                    size.titleStyle.copy(
                        color = VidzyTheme.colors.textOnPrimary,
                        textAlign = TextAlign.Right,
                    ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun VidzyAppBarCircle(
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(156.dp)
                .clip(CircleShape)
                .background(color, CircleShape),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 560, heightDp = 170)
@Composable
private fun VidzyAppBarLightPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            VidzyAppBar(
                title = "تاریخچه خرید اشتراک",
                onBackClick = {},
                size = VidzyAppBarSize.Medium,
            )
            VidzyAppBar(
                title = "تاریخچه خرید اشتراک",
                onBackClick = {},
                size = VidzyAppBarSize.Large,
            )
        }
    }
}

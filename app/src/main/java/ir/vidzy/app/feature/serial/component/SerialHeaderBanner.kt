package ir.vidzy.app.feature.serial.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.createImageUrl

@Composable
fun SerialHeaderBanner(
    modifier: Modifier = Modifier,
    image: String,
    showPlayButton: Boolean = false,
    tryAgain: Boolean = false,
    onBackClick: () -> Unit,
    onPlayClick: () -> Unit = {}
) {
    val model =
        image
            .takeIf { it.isNotBlank() }
            ?.let(::createImageUrl)
            ?: R.drawable.ic_image_placeholder
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {


        AsyncImage(
            model = model,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(68.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x00C7C7C7),
                            Color(0x1AC7C7C7),
                            VidzyTheme.colors.brandPrimary
                        )
                    )
                )
        )

        VidzyIconButton(
            buttonSpec = VidzyButtonSpec.Small,
            style = VidzyButtonStyle.Icon.Tonal,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .safeDrawingPadding()
                .align(Alignment.TopEnd),
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_back_transparent),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            },
            onClick = onBackClick
        )

        Text(
            text = stringResource(R.string.collection_page_title),
            style = VidzyTheme.typography.labelSmall,
            color = VidzyTheme.colors.textBrand,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .safeDrawingPadding()
                .clip(RoundedCornerShape(6.dp))
                .background(VidzyTheme.colors.primaryContainer)
                .padding(vertical = 7.dp)
                .padding(horizontal = 18.dp)
        )

        if (showPlayButton)
            VidzyButton(
                text = "",
                style = VidzyButtonStyle.Text.Tonal,
                buttonSpec = VidzyButtonSpec.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .align(Alignment.BottomCenter),
                leadingIcon = {
                    if (tryAgain)
                        Icon(
                            painter = painterResource(R.drawable.ic_try_again_purple),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    else
                        Icon(
                            painter = painterResource(R.drawable.ic_play_purple),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                },
                onClick = onPlayClick
            )

    }
}

@Preview
@Composable
private fun SerialHeaderBannerPreview() {
    ProvideVidzyTheme {
        Column {
            SerialHeaderBanner(
                showPlayButton = true,
                image = "",
                onBackClick = {},
                onPlayClick = {}
            )

            Spacer(modifier = Modifier.height(12.dp))

            SerialHeaderBanner(
                showPlayButton = false,
                image = "",
                onBackClick = {},
                onPlayClick = {}
            )
        }

    }
}

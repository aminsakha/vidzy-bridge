package ir.vidzy.app.feature.movies.single.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.createImageUrl

@Composable
fun MoviesHeaderBanner(
    modifier: Modifier = Modifier,
    image: String,
    productTypeName: String?,
    tryAgain: Boolean,
    showPlayButton: Boolean = false,
    onBackClick: () -> Unit,
    onPlayClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {

        AsyncImage(
            model = createImageUrl(image),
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

        if (!productTypeName.isNullOrBlank()) {
            Text(
                text = productTypeName,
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
        }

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
private fun MoviesHeaderBannerPreview() {
    ProvideVidzyTheme {
        Column {
            MoviesHeaderBanner(
                image = "",
                productTypeName = stringResource(R.string.film_page_title),
                tryAgain = true,
                showPlayButton = true,
                onBackClick = {},
            )

            Spacer(modifier = Modifier.height(12.dp))

            MoviesHeaderBanner(
                image = "",
                productTypeName = stringResource(R.string.film_page_title),
                tryAgain = false,
                onBackClick = {},
            )
        }

    }
}

package ir.vidzy.app.feature.challenge.list.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.airbnb.lottie.compose.*
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.model.ChallengeBannerUiModel
import ir.vidzy.app.util.extension.createFileUrlFromHash
import ir.vidzy.app.util.extension.createImageUrl

@Composable
fun ChallengeBanner(
    banner: ChallengeBannerUiModel?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
    ) {
        val jsonAnimationHash = banner?.jsonAnimationHash?.takeIf { it.isNotBlank() }
        if (jsonAnimationHash == null) {
            AsyncImage(
                model = banner?.imageHash?.takeIf { it.isNotBlank() }?.let(::createImageUrl),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(R.drawable.ic_image_placeholder),
                error = painterResource(R.drawable.ic_image_placeholder),
            )
        } else {
            val composition by
                rememberLottieComposition(
                    LottieCompositionSpec.Url(createFileUrlFromHash(jsonAnimationHash))
                )

            if (composition == null) {
                Image(
                    painter = painterResource(R.drawable.ic_image_placeholder),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
            } else {
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    VidzyTheme.colors.brandPrimary.copy(alpha = 0f),
                                    VidzyTheme.colors.brandPrimary,
                                )
                        )
                    )
        )
    }
}

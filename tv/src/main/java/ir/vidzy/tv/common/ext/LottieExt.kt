package ir.vidzy.tv.common.ext

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun LottieView(
    @RawRes animation: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    iterations: Int = LottieConstants.IterateForever,
    restartOnPlay: Boolean = false,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animation))
    val progress by
    animateLottieCompositionAsState(
        composition = composition,
        iterations = iterations,
        restartOnPlay = restartOnPlay,
    )

    LottieAnimation(
        composition = composition,
        contentScale = contentScale,
        progress = { progress },
        modifier = modifier,
    )
}

package ir.vidzy.tv.coreUi.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.transparent

@Composable
fun HeaderBanner(
    banner: String?,
    @StringRes whiteButtonText: Int? = R.string.banner_show_preview_film_button_text,
    @StringRes purpleButtonText: Int? = R.string.banner_show_film_button_text,
    @DrawableRes whiteButtonIcon: Int? = null,
    @DrawableRes purpleButtonIcon: Int? = R.drawable.ic_play_video_tv,
    isShowFilmVisible: Boolean = false,
    isShowPreviewFilmVisible: Boolean = false,
    isBackPressVisible: Boolean = false,
    isClickableBanner: Boolean = false,
    onBackPress: () -> Unit,
    onWhiteButtonClicked: () -> Unit,
    onPurpleButtonClicked: () -> Unit,
    onBannerClick: () -> Unit = {},
) {

    var isLoading by remember { mutableStateOf(false) }
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    var isFocused by remember { mutableStateOf(false) }
    var isBannerFocused by remember { mutableStateOf(false) }
    val scale by
        animateFloatAsState(targetValue = if (isFocused) 1.15f else 1f, label = "scaleAnim")
    val bannerScale by
        animateFloatAsState(targetValue = if (isBannerFocused) 1.1f else 1f, label = "scaleAnim")

    val bannerModifier =
        when {
            isLoading -> Modifier.fillMaxWidth().fillMaxHeight(0.45f).shimmer(shimmer)

            isClickableBanner ->
                Modifier.fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .focusable()
                    .onFocusChanged { isBannerFocused = it.isFocused }
                    .onKeyEvent { event ->
                        if (
                            event.type == KeyEventType.KeyDown &&
                                (event.key == Key.DirectionCenter ||
                                    event.key == Key.Enter ||
                                    event.key == Key.NumPadEnter)
                        ) {
                            onBannerClick()
                            true
                        } else false
                    }
                    .graphicsLayer {
                        scaleX = bannerScale
                        scaleY = bannerScale
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        onBannerClick()
                    }

            else -> Modifier.fillMaxWidth().fillMaxHeight(0.45f)
        }

    Box(
        modifier =
            Modifier.fillMaxWidth()
                .padding(end = 24.dp, top = 24.dp, start = 4.dp, bottom = 4.dp)
                .clip(
                    RoundedCornerShape(
                        topEnd = 8.dp,
                        topStart = 8.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 4.dp,
                    )
                )
    ) {
        AsyncImage(
            model = banner.createImageUrl(),
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_image_placeholder),
            modifier = bannerModifier,
            contentScale = ContentScale.FillBounds,
            onLoading = { isLoading = true },
            onSuccess = { isLoading = false },
            onError = { isLoading = false },
        )

        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(20.dp)
                    .background(
                        brush = Brush.verticalGradient(colors = listOf(transparent, Primary500))
                    )
                    .align(Alignment.BottomCenter)
        )

        if (isBackPressVisible)
            Image(
                painter = painterResource(R.drawable.ic_button_back),
                contentDescription = null,
                modifier =
                    Modifier.align(Alignment.TopEnd)
                        .padding(end = 14.dp, top = 14.dp)
                        .size(34.dp)
                        .shadow(45.dp)
                        .padding(top = 2.dp)
                        .onFocusChanged { isFocused = it.isFocused }
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            onBackPress()
                        },
            )

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier.align(AbsoluteAlignment.BottomLeft).padding(end = 40.dp, bottom = 25.dp),
        ) {
            if (isShowFilmVisible)
                purpleButtonText?.let {
                    PurpleButton(
                        textRes = it,
                        icon = purpleButtonIcon,
                        modifier = Modifier.height(35.dp).width(160.dp),
                        onClick = onPurpleButtonClicked,
                    )
                }

            if (isShowPreviewFilmVisible && isShowFilmVisible)
                Spacer(modifier = Modifier.width(6.dp))

            if (isShowPreviewFilmVisible)
                whiteButtonText?.let {
                    WhiteButton(
                        textRes = it,
                        icon = whiteButtonIcon,
                        modifier = Modifier.height(35.dp).width(160.dp),
                        onClick = onWhiteButtonClicked,
                    )
                }
        }
    }
}

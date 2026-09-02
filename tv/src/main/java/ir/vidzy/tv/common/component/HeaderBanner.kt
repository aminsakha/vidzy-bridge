package ir.vidzy.tv.common.component

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.createImageUrl
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun HeaderBanner(
    banner: String?,
    @StringRes whiteButtonText: Int? = R.string.banner_show_preview_film_button_text,
    @StringRes purpleButtonText: Int? = R.string.banner_show_film_button_text,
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

    val bannerModifier =
        when {
            isLoading -> Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .shimmer(shimmer)

            isClickableBanner ->
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .focusable()
                    .tvFocusableScale(1.15f)
                    .onPreviewKeyEvent { event ->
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
                    .noRippleClick { onBannerClick() }

            else -> Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
        }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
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
                Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .background(
                        brush =
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, VidzyTheme.colors.brandPrimary)
                            )
                    )
                    .align(Alignment.BottomCenter)
        )

        if (isBackPressVisible)
            Image(
                painter = painterResource(R.drawable.ic_button_back),
                contentDescription = null,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 14.dp, top = 14.dp)
                        .size(34.dp)
                        .shadow(45.dp)
                        .padding(top = 2.dp)
                        .tvFocusableScale(1.15f)
                        .noRippleClick { onBackPress() },
            )

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .align(AbsoluteAlignment.BottomLeft)
                    .padding(end = 40.dp, bottom = 25.dp),
        ) {
            if (isShowFilmVisible)
                purpleButtonText?.let {
                    VidzyButton(
                        text = stringResource(it),
                        modifier =
                            Modifier
                                .tvFocusableScale()
                                .noRippleClick { onPurpleButtonClicked() },
                        buttonSpec = VidzyButtonSpec.Medium,
                        onClick = {},
                    )
                }

            if (isShowPreviewFilmVisible && isShowFilmVisible)
                Spacer(modifier = Modifier.width(6.dp))

            if (isShowPreviewFilmVisible)
                whiteButtonText?.let {
                    VidzyButton(
                        text = stringResource(it),
                        modifier =
                            Modifier
                                .tvFocusableScale()
                                .noRippleClick { onWhiteButtonClicked() },
                        style = VidzyButtonStyle.Text.Tonal,
                        buttonSpec = VidzyButtonSpec.Medium,
                        onClick = {},
                    )
                }
        }
    }
}

package ir.vidzy.app.feature.player.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.ui.PlayVideoContract
import ir.vidzy.app.util.extension.createImageUrl

@Composable
fun AdvertisementControls(
    advertisement: PlayVideoContract.Advertisement,
    onSkipClick: () -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = modifier) {
            if (!advertisement.actionLink.isNullOrBlank()) {
                AdvertisementButton(
                    modifier = Modifier.align(Alignment.BottomStart),
                    text =
                        advertisement.title?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.single_action_link),
                    imageHash = advertisement.actionImageHash,
                    enabled = true,
                    onClick = onActionClick,
                )
            }

            if (advertisement.isSkippable) {
                val canSkip = advertisement.remainingSkipSeconds <= 0
                AdvertisementButton(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    text =
                        if (canSkip) {
                            stringResource(R.string.activity_play_skip_ads)
                        } else {
                            stringResource(
                                R.string.play_activity_seconds,
                                advertisement.remainingSkipSeconds,
                            )
                        },
                    imageHash = advertisement.skipImageHash,
                    enabled = canSkip,
                    onClick = onSkipClick,
                )
            }
        }
    }
}

@Composable
private fun AdvertisementButton(
    text: String,
    imageHash: String?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.skip_button_corner_radius))
    Row(
        modifier =
            modifier
                .height(dimensionResource(R.dimen.single_skipp_ads_height))
                .alpha(if (enabled) 1f else 0.72f)
                .clip(shape)
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(enabled = enabled, onClick = onClick)
                .padding(start = dimensionResource(R.dimen.margin_padding_xTiny)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = Color.White,
            style = VidzyTheme.typography.paragraphSmall,
        )

        if (!imageHash.isNullOrBlank()) {
            Spacer(Modifier.width(dimensionResource(R.dimen.margin_padding_xTiny)))
            AsyncImage(
                model = createImageUrl(imageHash),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(
                            width = dimensionResource(R.dimen.single_skipp_ads_width),
                            height = dimensionResource(R.dimen.single_skipp_ads_height),
                        )
                        .clip(shape),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

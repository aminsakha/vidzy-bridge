package ir.vidzy.app.feature.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.PlayVideoContract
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
    val shape = RoundedCornerShape(17.dp)
    Row(
        modifier =
            modifier
                .height(50.dp)
                .alpha(if (enabled) 1f else 0.72f)
                .clip(shape)
                .background(VidzyTheme.colors.brandSecondary.copy(alpha = 0.92f))
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = VidzyTheme.colors.textBrand,
            style = VidzyTheme.typography.paragraphSmall.copy(
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        if (!imageHash.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            AsyncImage(
                model = createImageUrl(imageHash),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(
                            width = 95.dp,
                            height = 50.dp,
                        )
                        .clip(shape),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun AdvertisementControlsPreview() {
    ProvideVidzyTheme {
        AdvertisementControls(
            advertisement =
                PlayVideoContract.Advertisement(
                    title = "خرید اشتراک",
                    actionLink = "https://example.com",
                    actionImageHash = null,
                    skipImageHash = null,
                    isSkippable = true,
                    remainingSkipSeconds = 0,
                ),
            onSkipClick = {},
            onActionClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun AdvertisementControlsCountingDownPreview() {
    ProvideVidzyTheme {
        AdvertisementControls(
            advertisement =
                PlayVideoContract.Advertisement(
                    title = "Learn More",
                    actionLink = "https://example.com",
                    actionImageHash = null,
                    skipImageHash = null,
                    isSkippable = true,
                    remainingSkipSeconds = 5,
                ),
            onSkipClick = {},
            onActionClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(16.dp),
        )
    }
}

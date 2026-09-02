package ir.vidzy.tv.videoPlayer.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun SkipAd(remainedSkippTime: Int, videoImage: String, onSkipAd: () -> Unit) {
    var userCanSkipAds by remember { mutableStateOf(false) }
    LaunchedEffect(remainedSkippTime) { if (remainedSkippTime <= 0) userCanSkipAds = true }

    Row(
        modifier =
            Modifier
                .padding(10.dp)
                .height(60.dp)
                .tvFocusableScale()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { if (userCanSkipAds) onSkipAd() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AsyncImage(
            model = videoImage,
            contentDescription = null,
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(3 / 2f),
            contentScale = ContentScale.Crop,
        )

        Text(
            text =
                if (userCanSkipAds) stringResource(R.string.activity_play_skip_ads)
                else stringResource(R.string.play_activity_seconds, remainedSkippTime),
            style = VidzyTheme.typography.labelMedium,
            color = VidzyTheme.colors.textOnPrimary,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}

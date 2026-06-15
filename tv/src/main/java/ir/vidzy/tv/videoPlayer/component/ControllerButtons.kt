package ir.vidzy.tv.videoPlayer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.ext.noRippleClick
import ir.vidzy.tv.coreUi.ext.tvFocusableScale

@Composable
fun ControllerButtons(
  isPlay: Boolean,
  onNextVideo: () -> Unit,
  onPauseVideo: () -> Unit,
  onResumeVideo: () -> Unit,
  onPlayStateChanged: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      painterResource(R.drawable.ic_next_video),
      null,
      tint = Color.White,
      modifier = Modifier.size(28.dp).tvFocusableScale(1.4f).noRippleClick { onNextVideo() },
    )

    Spacer(Modifier.width(14.dp))

    Icon(
      painterResource(if (isPlay) R.drawable.ic_play_white else R.drawable.ic_pause),
      null,
      tint = Color.White,
      modifier =
        Modifier.size(28.dp).tvFocusableScale(1.4f).noRippleClick {
          if (isPlay) onPauseVideo() else onResumeVideo()
          onPlayStateChanged(!isPlay)
        },
    )
  }
}

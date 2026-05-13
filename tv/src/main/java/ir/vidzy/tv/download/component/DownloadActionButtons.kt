package ir.vidzy.tv.download.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel

@Composable
fun DownloadActionButtons(
    state: DownloadStateUiModel,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit
) {

    Row(
        modifier = Modifier.width(80.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {

        Image(
            painter = painterResource(R.drawable.ic_delete_download),
            contentDescription = null,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onRemove() }
        )

        if (state == DownloadStateUiModel.IS_DOWNLOADING)
            Image(
                painter = painterResource(R.drawable.ic_pause),
                contentDescription = null,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPause() }
            )

        if (state == DownloadStateUiModel.IS_PAUSED)
            Image(
                painter = painterResource(R.drawable.ic_resume_download),
                contentDescription = null,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onResume() }
            )

        if (state == DownloadStateUiModel.HAS_ERROR)
            Image(
                painter = painterResource(R.drawable.ic_retry_download),
                contentDescription = null,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onRetry() }
            )

    }
}
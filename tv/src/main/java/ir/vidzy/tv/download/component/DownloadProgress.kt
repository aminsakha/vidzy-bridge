package ir.vidzy.tv.download.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel
import ir.vidzy.tv.coreUi.theme.colorErrorRed
import ir.vidzy.tv.coreUi.theme.primaryColorPurple200
import ir.vidzy.tv.coreUi.theme.primaryColorPurple700
import ir.vidzy.tv.coreUi.theme.secondaryColorYellow50

@Composable
fun DownloadProgress(percentDownloaded: Float, downloadState: DownloadStateUiModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(primaryColorPurple200)
            .padding(1.dp)
    ) {
        LinearProgressIndicator(
            progress = { percentDownloaded / 100 },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            trackColor = secondaryColorYellow50,
            color =
                if (downloadState == DownloadStateUiModel.HAS_ERROR) colorErrorRed
                else primaryColorPurple700,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}
package ir.vidzy.tv.download.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.tv.material3.Text
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel
import ir.vidzy.tv.coreUi.theme.AppTextStyles

@Composable
fun StateAndDownloadedSize(state: DownloadStateUiModel, size: Long, totalsSize: Long) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = state.toPersianState(), style = AppTextStyles.textPurple)

        Text(
            text = "${size / (1024 * 1024)}/ ${totalsSize / (1024 * 1024)} Mb",
            style = AppTextStyles.textPurple,
        )
    }
}

private fun DownloadStateUiModel.toPersianState(): String =
    when (this) {
        DownloadStateUiModel.DOWNLOAD_COMPLETED -> "دانلود شده"
        DownloadStateUiModel.IS_DOWNLOADING -> "در حال دانلود"
        DownloadStateUiModel.IS_PAUSED -> "در انتظار دانلود"
        DownloadStateUiModel.HAS_ERROR -> "دانلود با خطا مواجه شد"
    }

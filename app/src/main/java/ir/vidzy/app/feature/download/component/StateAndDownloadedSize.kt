package ir.vidzy.app.feature.download.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.model.DownloadStateUiModel

@Composable
fun StateAndDownloadedSize(state: DownloadStateUiModel, size: Long, totalsSize: Long) {

    val stateTextColor =
        if (state == DownloadStateUiModel.HAS_ERROR) VidzyTheme.colors.error
        else VidzyTheme.colors.textVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = state.toPersianState(),
            style = VidzyTheme.typography.overline,
            color = stateTextColor,
        )

        Text(
            text = "${size / (1024 * 1024)}/ ${totalsSize / (1024 * 1024)} Mb",
            style = VidzyTheme.typography.overline,
            color = VidzyTheme.colors.textVariant,
        )
    }
}

@Composable
private fun DownloadStateUiModel.toPersianState(): String =
    when (this) {
        DownloadStateUiModel.DOWNLOAD_COMPLETED -> stringResource(R.string.single_is_download_video)
        DownloadStateUiModel.IS_DOWNLOADING -> stringResource(R.string.single_activity_is_downloading)
        DownloadStateUiModel.IS_PAUSED -> stringResource(R.string.download_waiting_text)
        DownloadStateUiModel.HAS_ERROR -> stringResource(R.string.download_failed_text)
    }

@Preview
@Composable
private fun StateAndDownloadedSizePreview() {
    ProvideVidzyTheme {
        Column {
            StateAndDownloadedSize(DownloadStateUiModel.IS_DOWNLOADING, 33535, 23424234234)
            StateAndDownloadedSize(DownloadStateUiModel.IS_PAUSED, 33535, 23424234234)
            StateAndDownloadedSize(DownloadStateUiModel.DOWNLOAD_COMPLETED, 33535, 23424234234)
            StateAndDownloadedSize(DownloadStateUiModel.HAS_ERROR, 33535, 23424234234)
        }
    }
}

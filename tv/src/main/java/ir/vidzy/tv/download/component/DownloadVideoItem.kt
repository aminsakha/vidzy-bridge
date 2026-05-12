package ir.vidzy.tv.download.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel

@Composable
fun DownloadVideoItem(modifier: Modifier = Modifier, data: DownloadVideoItemModel) {

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = data.image,
            contentDescription = null,
            modifier = Modifier.width(94.dp).height(68.dp),
        )

        Column(
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NameAndPercent(name = data.title, percent = data.percentDownloaded.toString())

            LinearProgressIndicator(
                progress = { data.percentDownloaded },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview
@Composable
private fun DownloadVideoItemPreview() {

    DownloadVideoItem(
        data =
            DownloadVideoItemModel(
                videoId = 0,
                image = "",
                title = "تام و جری",
                type = ProductType.Serial,
                videoHash = "",
                downloadLink = "",
                downloadId = 0,
                downloadState = DownloadStateUiModel.IS_DOWNLOADING,
            )
    )

    DownloadVideoItem(
        data =
            DownloadVideoItemModel(
                videoId = 0,
                image = "",
                title = "تام و جری",
                type = ProductType.Serial,
                videoHash = "",
                downloadLink = "",
                downloadId = 0,
                downloadState = DownloadStateUiModel.DOWNLOAD_COMPLETED,
            )
    )

    DownloadVideoItem(
        data =
            DownloadVideoItemModel(
                videoId = 0,
                image = "",
                title = "تام و جری",
                type = ProductType.Serial,
                videoHash = "",
                downloadLink = "",
                downloadId = 0,
                downloadState = DownloadStateUiModel.IS_PAUSED,
            )
    )

    DownloadVideoItem(
        data =
            DownloadVideoItemModel(
                videoId = 0,
                image = "",
                title = "تام و جری",
                type = ProductType.Serial,
                videoHash = "",
                downloadLink = "",
                downloadId = 0,
                downloadState = DownloadStateUiModel.HAS_ERROR,
            )
    )
}

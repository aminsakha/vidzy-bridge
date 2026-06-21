package ir.vidzy.tv.download.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.progress.VidzyLinearProgress
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.common.ext.createImageUrl
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.model.DownloadStateUiModel
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel

@Composable
fun DownloadVideoItem(
    modifier: Modifier = Modifier,
    data: DownloadVideoItemModel,
    onRemove: (Long) -> Unit,
    onPause: (Long) -> Unit,
    onResume: (Long) -> Unit,
    onRetry: (Long) -> Unit,
    onItemClick: (Long, DownloadVideoItemModel) -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VidzyTheme.colors.onPrimary)
                .border(1.dp, color = VidzyTheme.colors.borderVariant)
                .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = data.image.createImageUrl(),
            contentDescription = null,
            modifier =
                Modifier
                    .padding(start = 2.dp)
                    .width(124.dp)
                    .height(88.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .noRippleClick { onItemClick(data.videoId, data) },
            contentScale = ContentScale.Crop,
        )

        Spacer(modifier.width(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(0.85f),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NameAndPercent(name = data.title, percent = data.percentDownloaded ?: 0f)

            Spacer(modifier.height(8.dp))

            VidzyLinearProgress(progress = (data.percentDownloaded ?: 0f) / 100)

            Spacer(modifier.height(8.dp))

            StateAndDownloadedSize(
                state = data.downloadState ?: DownloadStateUiModel.IS_PAUSED,
                size = data.downloadedBytes ?: 0,
                totalsSize = data.size ?: 0,
            )
        }

        Spacer(modifier.width(12.dp))

        DownloadActionButtons(
            state = data.downloadState ?: DownloadStateUiModel.IS_DOWNLOADING,
            onRemove = { onRemove(data.videoId) },
            onPause = { onPause(data.videoId) },
            onResume = { onResume(data.videoId) },
            onRetry = { onRetry(data.videoId) },
        )
    }
}

@Preview
@Composable
private fun DownloadVideoItemPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VidzyTheme.colors.onPrimary),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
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
                        percentDownloaded = 40f,
                        downloadedBytes = 121987972,
                        size = 123128673,
                    ),
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
                onItemClick = { _, _ -> },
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
                        percentDownloaded = 40f,
                        downloadedBytes = 1212,
                        size = 123176523,
                    ),
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
                onItemClick = { _, _ -> },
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
                        percentDownloaded = 100f,
                        downloadedBytes = 1212,
                        size = 1987723123,
                    ),
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
                onItemClick = { _, _ -> },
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
                        percentDownloaded = 40f,
                        downloadedBytes = 1212,
                        size = 123156623,
                    ),
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
                onItemClick = { _, _ -> },
            )
        }
    }
}

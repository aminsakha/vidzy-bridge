package ir.vidzy.app.feature.download.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import ir.vidzy.app.feature.download.model.DownloadStateUiModel
import ir.vidzy.app.feature.download.model.DownloadVideoItemModel
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.model.ProductType

@Composable
fun DownloadVideoItem(
    modifier: Modifier = Modifier,
    data: DownloadVideoItemModel,
    onRemove: (DownloadVideoItemModel) -> Unit,
    onPause: (DownloadVideoItemModel) -> Unit,
    onResume: (DownloadVideoItemModel) -> Unit,
    onRetry: (DownloadVideoItemModel) -> Unit,
    onItemClick: (DownloadVideoItemModel) -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VidzyTheme.colors.onPrimary)
                .border(1.dp, color = VidzyTheme.colors.borderVariant)
                .padding(8.dp)
                .clickable { onItemClick(data) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = createImageUrl(data.image),
            contentDescription = null,
            modifier =
                Modifier
                    .padding(start = 2.dp)
                    .width(94.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop,
        )

        Spacer(modifier.width(8.dp))

        Column(
            modifier = Modifier.weight(1f),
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

        Spacer(modifier.width(8.dp))

        DownloadActionButtons(
            state = data.downloadState ?: DownloadStateUiModel.IS_DOWNLOADING,
            onRemove = { onRemove(data) },
            onPause = { onPause(data) },
            onResume = { onResume(data) },
            onRetry = { onRetry(data) },
        )
    }
}

@Preview(device = "id:pixel")
@Composable
private fun DownloadVideoItemPreview() {
    ProvideVidzyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.surfaceBackground)
        ) {
            DownloadVideoItem(
                data = DownloadVideoItemModel(
                    0,
                    "تام و جری",
                    "تام و جری",
                    ProductType.Serial,
                    "",
                    "",
                    DownloadStateUiModel.DOWNLOAD_COMPLETED,
                    0,
                    0,
                    0,
                    0f
                ),
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
                onItemClick = {}
            )
        }
    }
}
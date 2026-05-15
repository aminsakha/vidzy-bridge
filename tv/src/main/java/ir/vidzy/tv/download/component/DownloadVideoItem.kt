package ir.vidzy.tv.download.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel
import ir.vidzy.tv.coreUi.theme.primaryColorPurple50
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel

@Composable
fun DownloadVideoItem(
    modifier: Modifier = Modifier,
    data: DownloadVideoItemModel,
    onRemove: (Long) -> Unit,
    onPause: (Long) -> Unit,
    onResume: (Long) -> Unit,
    onRetry: (Long) -> Unit,
    onItemClick: (Long, ProductType) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    val startPadding by animateDpAsState(
        targetValue = if (isFocused) 2.dp else 0.dp,
        label = "paddingAnim"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(white)
            .border(1.dp, color = primaryColorPurple50)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {

        AsyncImage(
            model = data.image.createImageUrl(),
            contentDescription = null,
            modifier = Modifier
                .padding(start = startPadding)
                .width(124.dp)
                .height(88.dp)
                .clip(RoundedCornerShape(4.dp))
                .onFocusChanged {
                    isFocused = it.isFocused
                }
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onItemClick(data.videoId, data.type ?: ProductType.Film) },
            contentScale = ContentScale.Crop,
        )

        Spacer(modifier.width(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(0.85f),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            NameAndPercent(name = data.title, percent = data.percentDownloaded)

            Spacer(modifier.height(8.dp))

            DownloadProgress(
                downloadState = data.downloadState ?: DownloadStateUiModel.IS_DOWNLOADING,
                percentDownloaded = data.percentDownloaded
            )

            Spacer(modifier.height(8.dp))

            StateAndDownloadedSize(
                state = data.downloadState ?: DownloadStateUiModel.IS_PAUSED,
                size = data.downloadedBytes ?: 0,
                totalsSize = data.size ?: 0
            )
        }

        Spacer(modifier.width(12.dp))

        DownloadActionButtons(
            state = data.downloadState ?: DownloadStateUiModel.IS_DOWNLOADING,
            onRemove = { onRemove(data.videoId) },
            onPause = { onPause(data.videoId) },
            onResume = { onResume(data.videoId) },
            onRetry = { onRetry(data.videoId) }
        )
    }
}

@Preview
@Composable
private fun DownloadVideoItemPreview() {

    Column(
        modifier = Modifier.background(white),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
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
                    size = 123128673
                ),
            onRemove = {},
            onPause = {},
            onResume = {},
            onRetry = {},
            onItemClick = { _, _ -> }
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
                    size = 123176523
                ),
            onRemove = {},
            onPause = {},
            onResume = {},
            onRetry = {},
            onItemClick = { _, _ -> }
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
                    size = 1987723123
                ),
            onRemove = {},
            onPause = {},
            onResume = {},
            onRetry = {},
            onItemClick = { _, _ -> }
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
                    size = 123156623
                ),
            onRemove = {},
            onPause = {},
            onResume = {},
            onRetry = {},
            onItemClick = { _, _ -> }
        )

    }
}

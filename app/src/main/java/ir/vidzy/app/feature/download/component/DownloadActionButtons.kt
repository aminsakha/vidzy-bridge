package ir.vidzy.app.feature.download.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.model.DownloadStateUiModel

@Composable
fun DownloadActionButtons(
    modifier: Modifier = Modifier,
    state: DownloadStateUiModel,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
) {

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {

        if (state == DownloadStateUiModel.IS_DOWNLOADING)
            Icon(
                painter = painterResource(R.drawable.ic_pause),
                tint = VidzyTheme.colors.brandPrimary,
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clickable { onPause() }
            )

        if (state == DownloadStateUiModel.IS_PAUSED)
            Icon(
                painter = painterResource(R.drawable.ic_resume_download),
                tint = VidzyTheme.colors.brandPrimary,
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clickable { onResume() }
            )

        if (state == DownloadStateUiModel.HAS_ERROR)
            Icon(
                painter = painterResource(R.drawable.ic_retry_download),
                tint = VidzyTheme.colors.brandPrimary,
                contentDescription = null,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clickable { onRetry() }
            )

        Icon(
            painter = painterResource(R.drawable.ic_delete_download),
            tint = VidzyTheme.colors.brandPrimary,
            contentDescription = null,
            modifier = Modifier.clickable { onRemove() }
        )
    }
}

@Preview
@Composable
private fun DownloadActionButtonsPreview() {

    ProvideVidzyTheme {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .padding(12.dp)
                .background(VidzyTheme.colors.onPrimary),
        ) {
            DownloadActionButtons(
                state = DownloadStateUiModel.IS_DOWNLOADING,
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
            )

            Spacer(modifier = Modifier.height(6.dp))

            DownloadActionButtons(
                state = DownloadStateUiModel.IS_PAUSED,
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
            )

            Spacer(modifier = Modifier.height(6.dp))

            DownloadActionButtons(
                state = DownloadStateUiModel.HAS_ERROR,
                onRemove = {},
                onPause = {},
                onResume = {},
                onRetry = {},
            )
        }
    }
}

package ir.vidzy.tv.download.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.model.DownloadStateUiModel

@Composable
fun DownloadActionButtons(
    state: DownloadStateUiModel,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
) {

    Row(
        modifier = Modifier.width(80.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        VidzyIconButton(
            modifier = Modifier
                .tvFocusableScale(1.2f)
                .noRippleClick { onRemove() },
            buttonSpec = VidzyButtonSpec.Medium,
            style = VidzyButtonStyle.Icon.NoBack,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_download),
                    tint = VidzyTheme.colors.brandPrimary,
                    contentDescription = null,
                )
            },
            onClick = { onRemove() },
        )

        if (state == DownloadStateUiModel.IS_DOWNLOADING)
            VidzyIconButton(
                modifier = Modifier
                    .tvFocusableScale(1.2f)
                    .noRippleClick { onPause() },
                buttonSpec = VidzyButtonSpec.Medium,
                style = VidzyButtonStyle.Icon.NoBack,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_pause),
                        tint = VidzyTheme.colors.brandPrimary,
                        contentDescription = null,
                    )
                },
                onClick = { onPause() },
            )

        if (state == DownloadStateUiModel.IS_PAUSED)
            VidzyIconButton(
                modifier = Modifier
                    .tvFocusableScale(1.2f)
                    .noRippleClick { onResume() },
                buttonSpec = VidzyButtonSpec.Medium,
                style = VidzyButtonStyle.Icon.NoBack,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_resume_download),
                        tint = VidzyTheme.colors.brandPrimary,
                        contentDescription = null,
                    )
                },
                onClick = { onResume() },
            )

        if (state == DownloadStateUiModel.HAS_ERROR)
            VidzyIconButton(
                modifier = Modifier
                    .tvFocusableScale(1.2f)
                    .noRippleClick { onRetry() },
                buttonSpec = VidzyButtonSpec.Medium,
                style = VidzyButtonStyle.Icon.NoBack,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_retry_download),
                        tint = VidzyTheme.colors.brandPrimary,
                        contentDescription = null,
                    )
                },
                onClick = { onRetry() },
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

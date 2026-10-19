package ir.vidzy.app.feature.player.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.dialog.*
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.PlayVideoContract

@Composable
fun PlayerDialogs(
    dialogState: PlayVideoContract.DialogState?,
    qualityOptions: List<PlayVideoContract.TrackOption>,
    onDismiss: () -> Unit,
    onBuySubscription: () -> Unit,
    onTrackSelected: (PlayVideoContract.TrackOption) -> Unit,
) {
    when (dialogState) {
        PlayVideoContract.DialogState.Premium ->
            VidzyCommonDialog(
                title = stringResource(R.string.dialog_end_episode_freemium_title),
                description = stringResource(R.string.dialog_end_freemium_description),
                confirmButtonText = stringResource(R.string.dialog_update_buy_subscription),
                size = VidzyDialogSize.Medium,
                onDismissRequest = onDismiss,
                onConfirmClick = onBuySubscription,
            )

        PlayVideoContract.DialogState.Quality ->
            TrackSelectionDialog(
                options = qualityOptions,
                onDismiss = onDismiss,
                onSelected = onTrackSelected,
            )

        null -> Unit
    }
}

@Composable
private fun TrackSelectionDialog(
    options: List<PlayVideoContract.TrackOption>,
    onDismiss: () -> Unit,
    onSelected: (PlayVideoContract.TrackOption) -> Unit,
) {
    VidzyDialog(
        size = VidzyDialogSize.Medium,
        sizeMode = DialogSizeMode.WrapHeight,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.video_qualitySelector),
                modifier = Modifier.fillMaxWidth(),
                color = VidzyTheme.colors.textBrand,
                style = VidzyTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                itemsIndexed(
                    items = options,
                    key = { index, option -> "${option.id}:$index" },
                ) { _, option ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onSelected(option) }
                                .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option.isSelected,
                            onClick = { onSelected(option) },
                        )
                        Text(
                            text = option.label,
                            color = VidzyTheme.colors.textBrand,
                            style = VidzyTheme.typography.paragraphMedium,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PremiumDialogPreview() {
    ProvideVidzyTheme {
        PlayerDialogs(
            dialogState = PlayVideoContract.DialogState.Premium,
            qualityOptions = emptyList(),
            onDismiss = {},
            onBuySubscription = {},
            onTrackSelected = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun QualityDialogPreview() {
    ProvideVidzyTheme {
        PlayerDialogs(
            dialogState = PlayVideoContract.DialogState.Quality,
            qualityOptions =
                listOf(
                    PlayVideoContract.TrackOption("1", "1080p", null, null, true),
                    PlayVideoContract.TrackOption("2", "720p", null, null, false),
                    PlayVideoContract.TrackOption("3", "480p", null, null, false),
                ),
            onDismiss = {},
            onBuySubscription = {},
            onTrackSelected = {},
        )
    }
}

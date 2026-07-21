package ir.vidzy.app.feature.player.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.*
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
                title = stringResource(R.string.video_qualitySelector),
                options = qualityOptions,
                onDismiss = onDismiss,
                onSelected = onTrackSelected,
            )

        null -> Unit
    }
}
@Composable
private fun TrackSelectionDialog(
    title: String,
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
                text = title,
                modifier = Modifier.fillMaxWidth(),
                color = VidzyTheme.colors.textBrand,
                style = VidzyTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                items(items = options, key = { it.id }) { option ->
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
@Composable
fun UsageTimerLockOverlay(onExitClick: () -> Unit) {
    val exitFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { exitFocusRequester.requestFocus() }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        }
                    }
                },
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_lock_timer),
                contentDescription = null,
            )
            Text(
                text = stringResource(R.string.timer_finished_description),
                color = Color.White,
                style = VidzyTheme.typography.titleMedium,
            )
            VidzyButton(
                text = stringResource(R.string.timer_finished_exit_button),
                onClick = onExitClick,
                modifier = Modifier.focusRequester(exitFocusRequester),
                style = VidzyButtonStyle.Text.Filled.Primary,
                buttonSpec = VidzyButtonSpec.Medium,
            )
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

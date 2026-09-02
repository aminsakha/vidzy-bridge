package ir.vidzy.tv.common.component.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R

@Composable
fun NoInternetDialog(
    onDismiss: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
    onDenied: (() -> Unit)? = null,
) {
    ConfirmationDialog(
        image = R.drawable.bg_download_dialog,
        title = R.string.download_dialog_title,
        description = R.string.dialog_download_description_text,
        buttonAcceptText = R.string.dialog_download_downloads,
        buttonDeniedText = R.string.dialog_download_try_again,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
        onDenied = onDenied,
    )
}

@Preview(device = "id:tv_4k")
@Composable
fun NoInternetDialogPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.brandPrimary),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            NoInternetDialog(onDenied = {}, onConfirm = {}, onDismiss = {})
        }
    }
}

package ir.vidzy.tv.coreUi.component.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import ir.vidzy.app.tv.R

@Composable
fun Boolean.NoInternetDialog(
    onDismiss: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
    onDenied: (() -> Unit)? = null
) {

    ConfirmationDialog(
        showDialog = this,
        image = R.drawable.bg_download_dialog,
        title = R.string.download_dialog_title,
        description = R.string.dialog_download_description_text,
        buttonAcceptText = R.string.dialog_download_downloads,
        buttonDeniedText = R.string.dialog_download_try_again,
        buttonAcceptIcon = R.drawable.ic_download,
        buttonDeniedIcon = R.drawable.ic_try_again_light_purple,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
        onDenied = onDenied
    )
}

@PreviewLightDark
@Composable
fun NoInternetDialogPreview() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        true.NoInternetDialog(
            onDenied = {},
            onConfirm = {},
            onDismiss = {}
        )
    }
}
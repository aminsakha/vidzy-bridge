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
fun Boolean.ServerErrorDialog(onRetry: () -> Unit, onDismiss: () -> Unit) {
    InformationDialog(
        showDialog = this,
        image = R.drawable.bg_problem_purple,
        title = null,
        description = R.string.error_server_timeout,
        buttonText = R.string.dialog_download_try_again,
        onDismiss = onDismiss,
        onConfirm = onRetry
    )
}

@PreviewLightDark
@Composable
fun ServerErrorDialogPreview() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        true.ServerErrorDialog(
            onRetry = {},
            onDismiss = {}
        )
    }
}
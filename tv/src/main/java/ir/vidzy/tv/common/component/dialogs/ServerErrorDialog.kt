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
fun ServerErrorDialog(onRetry: () -> Unit, onDismiss: () -> Unit) {
    InformationDialog(
        image = R.drawable.bg_problem_purple,
        title = null,
        description = R.string.error_server_timeout,
        buttonText = R.string.dialog_download_try_again,
        onDismiss = onDismiss,
        onConfirm = onRetry,
    )
}

@Preview(device = "id:tv_4k")
@Composable
fun ServerErrorDialogPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.brandPrimary),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            ServerErrorDialog(onRetry = {}, onDismiss = {})
        }
    }
}

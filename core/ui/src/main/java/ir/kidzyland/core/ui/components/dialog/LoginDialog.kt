package ir.kidzyland.core.ui.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme

@Composable
fun LoginDialog(
    onLoginClick: () -> Unit,
    onDismissRequest: () -> Unit
) {
    VidzyCommonDialog(
        title = stringResource(R.string.login_dialog_title),
        confirmButtonText = stringResource(R.string.login_dialog_button_text),
        onConfirmClick = onLoginClick,
        onDismissRequest = onDismissRequest
    )
}

@Preview
@Composable
private fun LoginDialogPreview() {
    ProvideVidzyTheme {
        LoginDialog({}, {})
    }
}
package ir.kidzyland.core.ui.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.R

@Composable
fun AuthorizedChildRequiredDialog(onDismissRequest: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    ParandeConfirmationDialog(
        message = stringResource(R.string.authorized_child_required),
        confirmText = stringResource(R.string.authorized_child_required_confirm),
        onConfirm = {
            onDismissRequest()
            runCatching { uriHandler.openUri("https://zypod.ir/") }
        },
        onDismissRequest = onDismissRequest,
    )
}

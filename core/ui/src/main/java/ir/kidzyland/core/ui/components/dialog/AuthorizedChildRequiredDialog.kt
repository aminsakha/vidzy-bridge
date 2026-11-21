package ir.kidzyland.core.ui.components.dialog

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.R

@Composable
fun AuthorizedChildRequiredDialog(
    @StringRes messageRes: Int = R.string.authorized_child_required,
    @StringRes confirmTextRes: Int = R.string.authorized_child_required_confirm,
    onDismissRequest: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    ParandeConfirmationDialog(
        message = stringResource(messageRes),
        confirmText = stringResource(confirmTextRes),
        onConfirm = {
            onDismissRequest()
            runCatching { uriHandler.openUri("https://zypod.ir/") }
        },
        onDismissRequest = onDismissRequest,
    )
}

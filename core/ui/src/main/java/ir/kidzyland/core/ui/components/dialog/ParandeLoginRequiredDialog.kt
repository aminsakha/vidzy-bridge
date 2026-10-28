package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun ParandeLoginRequiredDialog(
    onLoginClick: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ParandeConfirmationDialog(
        title = stringResource(R.string.login_required_message),
        confirmText = stringResource(R.string.login_required_login),
        dismissText = stringResource(R.string.login_required_dismiss),
        onConfirm = rememberParandeClickAfterPress(onLoginClick),
        onDismissRequest = onDismissRequest,
        modifier = modifier.heightIn(min = 224.dp),
    )
}

@Preview(name = "نیاز به ورود", locale = "fa", widthDp = 360, heightDp = 272)
@Composable
private fun ParandeLoginRequiredDialogPreview() {
    ProvideParandeTheme {
        ParandeLoginRequiredDialog(onLoginClick = {}, onDismissRequest = {})
    }
}

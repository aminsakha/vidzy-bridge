package ir.kidzyland.core.ui.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.R

@Composable
fun FeatureUnavailableDialog(onBack: () -> Unit) {
    ParandeConfirmationDialog(
        message = stringResource(R.string.feature_unavailable_message),
        confirmText = stringResource(R.string.feature_unavailable_back),
        onConfirm = onBack,
        onDismissRequest = {},
        dismissible = false,
    )
}

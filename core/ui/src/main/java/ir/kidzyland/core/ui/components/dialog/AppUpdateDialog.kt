package ir.kidzyland.core.ui.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.R

@Composable
fun AppUpdateDialog(
    title: String,
    description: String,
    newFeatures: List<String>,
    canDismiss: Boolean,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val message = description.ifBlank { stringResource(R.string.app_update_description) }

    ParandeConfirmationDialog(
        title = title.ifBlank { stringResource(R.string.app_update_title) },
        message = buildString {
            append(message)
            newFeatures.filter { it.isNotBlank() }.forEach { feature ->
                append("\n• ")
                append(feature)
            }
        },
        confirmText = stringResource(R.string.app_update_confirm),
        dismissText = if (canDismiss) stringResource(R.string.app_update_later) else null,
        dismissible = canDismiss,
        onConfirm = onUpdate,
        onDismissRequest = onDismiss,
    )
}

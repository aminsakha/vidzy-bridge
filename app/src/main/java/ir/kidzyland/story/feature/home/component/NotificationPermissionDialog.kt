package ir.kidzyland.story.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.dialog.ParandeDialog
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun NotificationPermissionDialog(onConfirm: () -> Unit, onDismissRequest: () -> Unit) {
    ParandeDialog(onDismissRequest = onDismissRequest) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = stringResource(R.string.notification_permission_title),
                style = ParandeTheme.typography.titleMedium,
                color = ParandeTheme.colors.textBrand,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.notification_permission_message),
                style = ParandeTheme.typography.bodyLarge,
                color = ParandeTheme.colors.textOnSurface,
                textAlign = TextAlign.Center,
            )
            ParandeButton(
                text = stringResource(R.string.notification_permission_confirm),
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
            )
            ParandeButton(
                text = stringResource(R.string.notification_permission_dismiss),
                onClick = onDismissRequest,
                modifier = Modifier.fillMaxWidth(),
                color = ParandeButtonColor.Secondary,
            )
        }
    }
}

@Preview(name = "اجازه اعلان برای والدین", locale = "fa", widthDp = 360, showBackground = true)
@Composable
private fun NotificationPermissionDialogPreview() {
    ProvideParandeTheme { NotificationPermissionDialog(onConfirm = {}, onDismissRequest = {}) }
}

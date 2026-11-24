package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
fun ParandeConfirmationDialog(
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    dismissText: String? = null,
    dismissible: Boolean = true,
) {
    ParandeDialog(onDismissRequest = onDismissRequest, modifier = modifier, dismissible = dismissible) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (message == null) 32.dp else 24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                title?.let {
                    Text(
                        text = it,
                        modifier = Modifier.widthIn(max = if (message == null) 194.dp else Dp.Unspecified).fillMaxWidth(),
                        style = ParandeTheme.typography.titleMedium,
                        color = ParandeTheme.colors.textBrand,
                        textAlign = TextAlign.Center,
                    )
                }
                message?.let {
                    Text(
                        text = it,
                        style = if (title == null) ParandeTheme.typography.bodyLarge else ParandeTheme.typography.bodyMedium,
                        color = ParandeTheme.colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Column(
                Modifier.widthIn(max = if (dismissText == null) Dp.Unspecified else 170.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ParandeButton(text = confirmText, onClick = onConfirm, modifier = Modifier.fillMaxWidth())
                dismissText?.let {
                    ParandeButton(
                        text = it,
                        onClick = onDismissRequest,
                        modifier = Modifier.fillMaxWidth(),
                        color = ParandeButtonColor.Secondary,
                    )
                }
            }
        }
    }
}

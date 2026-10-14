package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun ParandeLoginRequiredDialog(
    onLoginClick: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ParandeDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.heightIn(min = 224.dp),
    ) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Text(
                text = stringResource(R.string.login_required_message),
                modifier = Modifier.widthIn(max = 194.dp).fillMaxWidth(),
                style = ParandeTheme.typography.titleMedium,
                color = ParandeTheme.colors.textBrand,
                textAlign = TextAlign.Center,
            )
            Column(
                Modifier.widthIn(max = 170.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ParandeButton(
                    text = stringResource(R.string.login_required_login),
                    onClick = rememberParandeClickAfterPress(onLoginClick),
                    modifier = Modifier.fillMaxWidth(),
                )
                ParandeButton(
                    text = stringResource(R.string.login_required_dismiss),
                    onClick = onDismissRequest,
                    modifier = Modifier.fillMaxWidth(),
                    color = ParandeButtonColor.Secondary,
                )
            }
        }
    }
}

@Preview(name = "نیاز به ورود", locale = "fa", widthDp = 360, heightDp = 272)
@Composable
private fun ParandeLoginRequiredDialogPreview() {
    ProvideParandeTheme {
        ParandeLoginRequiredDialog(onLoginClick = {}, onDismissRequest = {})
    }
}

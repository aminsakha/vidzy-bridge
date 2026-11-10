package ir.kidzyland.story.feature.crashrecovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.core.ui.R as CoreR

@Composable
internal fun CrashRecoveryScreen(
    isRestarting: Boolean,
    restartFailed: Boolean,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(CoreR.drawable.full_screen_error_illustration),
            contentDescription = null,
            modifier = Modifier.size(160.dp),
        )
        Text(
            text = stringResource(R.string.crash_recovery_title),
            style = ParandeTheme.typography.titleLarge,
            color = ParandeTheme.colors.textBrand,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(
                if (restartFailed) R.string.crash_recovery_restart_failed
                else R.string.crash_recovery_description
            ),
            style = ParandeTheme.typography.bodyLarge,
            color = ParandeTheme.colors.textOnSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        ParandeButton(
            text = stringResource(R.string.crash_recovery_restart),
            onClick = onRestart,
            modifier = Modifier.widthIn(max = 266.dp).fillMaxWidth(),
            enabled = !isRestarting,
            loading = isRestarting,
            trailingIcon = CoreR.drawable.ic_parande_retry,
        )
    }
}

@Preview(name = "بازگشت به پرنده", widthDp = 360, heightDp = 760, locale = "fa")
@Composable
private fun CrashRecoveryPreview() {
    ProvideParandeTheme {
        CrashRecoveryScreen(isRestarting = false, restartFailed = false, onRestart = {})
    }
}

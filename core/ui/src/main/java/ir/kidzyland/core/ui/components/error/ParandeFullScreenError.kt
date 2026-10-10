package ir.kidzyland.core.ui.components.error

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun ParandeFullScreenError(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    message: UiText = UiText.StringResource(R.string.full_screen_error_message),
    description: UiText = UiText.StringResource(R.string.full_screen_error_description),
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 130.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message.asString(),
            style = ParandeTheme.typography.titleLarge,
            color = ParandeTheme.colors.textBrand,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = description.asString(),
            style = ParandeTheme.typography.bodyLarge,
            color = ParandeTheme.colors.textOnSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        ParandeButton(
            text = stringResource(R.string.full_screen_error_retry),
            onClick = onRetryClick,
            modifier = Modifier.widthIn(max = 266.dp).fillMaxWidth(),
            trailingIcon = R.drawable.ic_parande_retry,
        )
        Spacer(Modifier.height(109.dp))
        Image(
            painter = painterResource(R.drawable.full_screen_error_illustration),
            contentDescription = null,
            modifier = Modifier.size(227.dp),
        )
    }
}

@Preview(name = "خطای تمام‌صفحه", widthDp = 360, heightDp = 760)
@Preview(name = "خطا با متن بزرگ", widthDp = 360, heightDp = 560, fontScale = 1.5f)
@Composable
private fun ParandeFullScreenErrorPreview() {
    ProvideParandeTheme {
        ParandeFullScreenError(
            onRetryClick = {},
            modifier = Modifier.background(ParandeTheme.colors.surfaceBackground),
        )
    }
}

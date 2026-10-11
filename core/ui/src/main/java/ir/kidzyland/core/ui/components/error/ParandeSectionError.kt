package ir.kidzyland.core.ui.components.error

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonContainer
import ir.kidzyland.core.ui.components.button.ResolvedParandeButtonColors
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun ParandeSectionError(onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            ParandeButtonContainer(
                modifier = Modifier.matchParentSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ResolvedParandeButtonColors(
                    container = ParandeTheme.colors.surface,
                    content = ParandeTheme.colors.textBrand,
                    border = ParandeTheme.colors.borderDefault,
                ),
                hasBorder = true,
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.section_error_message),
                        style = ParandeTheme.typography.bodyLarge,
                        color = ParandeTheme.colors.textBrand,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.section_error_description),
                        style = ParandeTheme.typography.bodyLarge,
                        color = ParandeTheme.colors.textBrand,
                        textAlign = TextAlign.Center,
                    )
                }
                ParandeButton(
                    text = stringResource(R.string.full_screen_error_retry),
                    onClick = onRetryClick,
                    modifier = Modifier.width(163.dp),
                    trailingIcon = R.drawable.ic_parande_retry,
                )
            }
        }
    }
}

@Preview(name = "خطای بخشی", widthDp = 360, locale = "fa")
@Composable
private fun ParandeSectionErrorPreview() {
    ProvideParandeTheme {
        ParandeSectionError(onRetryClick = {}, modifier = Modifier.padding(horizontal = 24.dp))
    }
}

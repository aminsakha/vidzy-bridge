package ir.kidzyland.core.ui.components.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ParandeLoadingIndicator(
    modifier: Modifier = Modifier,
    showContainer: Boolean = false,
) {
    if (showContainer) {
        ContainedLoadingIndicator(
            modifier = modifier,
            containerColor = ParandeTheme.colors.primaryContainer,
            indicatorColor = ParandeTheme.colors.brandPrimary,
        )
    } else {
        LoadingIndicator(
            modifier = modifier,
            color = ParandeTheme.colors.brandPrimary,
        )
    }
}

@Preview(showBackground = true, widthDp = 144, heightDp = 88)
@Composable
private fun ParandeLoadingIndicatorPreview() {
    ProvideParandeTheme {
        Row(
            modifier =
                Modifier.background(ParandeTheme.colors.surfaceCard)
                    .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeLoadingIndicator()
            ParandeLoadingIndicator(showContainer = true)
        }
    }
}

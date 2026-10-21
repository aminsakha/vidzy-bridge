package ir.kidzyland.story.feature.allcategories.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun CategoryStoriesPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground).padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.categories_select_category),
            style = ParandeTheme.typography.bodyLarge,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
    }
}

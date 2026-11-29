package ir.kidzyland.story.feature.search.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R

@Composable
fun SearchPromptIllustration(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            modifier = Modifier.size(255.dp),
            painter = painterResource(R.drawable.search_empty),
            contentDescription = null
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.search_stories),
            style = ParandeTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = ParandeTheme.colors.textBrand
        )
    }
}

@Preview(name = "تصویر پرنده جستجو")
@Composable
private fun SearchPromptIllustrationPreview() {
    ProvideParandeTheme {
        SearchPromptIllustration()
    }
}
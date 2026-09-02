package ir.vidzy.app.feature.download.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun NameAndPercent(name: String, percent: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = name,
            style = VidzyTheme.typography.labelSmall,
            color = VidzyTheme.colors.textBrand,
        )

        Text(
            text = "${percent.toInt()}%",
            style = VidzyTheme.typography.labelSmall,
            color = VidzyTheme.colors.textBrand,
        )
    }
}

@Preview
@Composable
private fun NameAndPercentPreview() {
    ProvideVidzyTheme {
        NameAndPercent("tom and jery", 34f)
    }
}
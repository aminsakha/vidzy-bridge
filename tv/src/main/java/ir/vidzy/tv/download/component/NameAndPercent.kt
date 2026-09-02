package ir.vidzy.tv.download.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.tv.material3.Text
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

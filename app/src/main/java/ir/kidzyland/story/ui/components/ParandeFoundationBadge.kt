package ir.kidzyland.story.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.story.ui.theme.ParandeTheme
import ir.kidzyland.story.ui.theme.ProvideParandeTheme

@Composable
fun ParandeFoundationBadge(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(
            text = "پرنده هدینگ بزرگ",
            style = ParandeTheme.typography.headingLarge.copy(
                color = ParandeTheme.colors.textOnSurface,
            ),
        )

        BasicText(
            text = "پرنده عنوان بزرگ",
            style = ParandeTheme.typography.titleLarge.copy(
                color = ParandeTheme.colors.textOnSurface,
            ),
        )

        BasicText(
            text = "پرنده لیبل متوسط",
            style = ParandeTheme.typography.labelMedium.copy(
                color = ParandeTheme.colors.textOnSurfaceVariant,
            ),
        )

        Text(
            text = "این یک متن نمونه برای ارزیابی تایپوگرافی پرنده است",
            style = ParandeTheme.typography.paragraphLarge,
            color = ParandeTheme.colors.textOnSurface
        )

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ParandeTheme.colors.brandSecondary),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFDEE7FF)
@Composable
private fun ParandeFoundationBadgeLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        ParandeFoundationBadge(
            modifier = Modifier
                .fillMaxWidth()
                .background(ParandeTheme.colors.surfaceBackground)
                .border(width = 1.dp, color = ParandeTheme.colors.borderDivider)
                .padding(15.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67)
@Composable
private fun ParandeFoundationBadgeDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        ParandeFoundationBadge(
            modifier = Modifier
                .fillMaxWidth()
                .background(ParandeTheme.colors.surfaceBackground)
                .border(width = 1.dp, color = ParandeTheme.colors.borderDivider)
                .padding(15.dp)
        )
    }
}

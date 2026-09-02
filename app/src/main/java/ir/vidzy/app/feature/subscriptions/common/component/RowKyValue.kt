package ir.vidzy.app.feature.subscriptions.common.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun RowKyValue(
    modifier: Modifier = Modifier,
    key: String,
    value: String
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = key,
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textBrand
            )

            Text(
                text = value,
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textBrand
            )
        }

        HorizontalDivider(
            modifier = Modifier
                .padding(top = 12.dp)
                .background(VidzyTheme.colors.borderVariant)
        )
    }

}

@Preview
@Composable
private fun RowKyValuePreview() {
    ProvideVidzyTheme {
        RowKyValue(key = "مبلغ اشتراک :", value = "20 هزار تومان")
    }
}
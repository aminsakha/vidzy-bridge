package ir.vidzy.app.feature.movies.single.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
fun MoviesDescription(
    modifier: Modifier = Modifier,
    description: String,
    ageRange: Int
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = description,
            style = VidzyTheme.typography.bodySmall,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Right,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Absolute.Right
        ) {

            Text(
                text = stringResource(R.string.serial_age_rage_description, ageRange),
                style = VidzyTheme.typography.bodySmall,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(8.dp)
            )

            Text(
                text = "$ageRange +",
                style = VidzyTheme.typography.bodySmall,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(VidzyTheme.colors.brandSecondary)
                    .padding(vertical = 4.dp)
                    .padding(horizontal = 6.dp)
            )
        }
    }
}

@Preview
@Composable
private fun MoviesDescriptionPreview() {
    ProvideVidzyTheme {
        MoviesDescription(
            description = "این انیمه در مورد دختری ۱۰ ساله به اسم ارمیا چیهیرو است. چیهیرو یک روز تابستانی به همراه والدین خود آکیو (پدر) و یوکو (مادر) به شهر دیگری نقل مکان می\u200Cکنند. در راه چهیرو یک مجسمه عجیب می\u200Cبیند و",
            ageRange = 12
        )
    }
}
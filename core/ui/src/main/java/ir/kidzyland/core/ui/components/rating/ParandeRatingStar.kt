package ir.kidzyland.core.ui.components.rating

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun ParandeRatingStar(
    rating: Float,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(ratingStarResource(rating)),
        contentDescription = null,
        modifier = modifier.size(16.dp),
    )
}

@DrawableRes
private fun ratingStarResource(rating: Float): Int =
    when {
        rating >= 4.5f -> R.drawable.ic_rating_star_100
        rating >= 3.5f -> R.drawable.ic_rating_star_70
        rating >= 3f -> R.drawable.ic_rating_star_50
        else -> R.drawable.ic_rating_star_20
    }

@Preview(name = "درجه‌های پرشدن ستاره", showBackground = true)
@Composable
private fun ParandeRatingStarPreview() {
    ProvideParandeTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2f, 3f, 4f, 5f).forEach { rating ->
                ParandeRatingStar(rating = rating, modifier = Modifier.size(24.dp))
            }
        }
    }
}

package ir.vidzy.app.feature.favorite.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
fun FavoriteEmptyList(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(R.drawable.bg_no_favourites),
            contentDescription = null,
            modifier = Modifier.size(140.dp)
        )

        Text(
            text = stringResource(R.string.profile_favourites_empty_description),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

    }
}

@Preview
@Composable
private fun DownloadEmptyListPreview() {
    ProvideVidzyTheme {
        FavoriteEmptyList()
    }
}

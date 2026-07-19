package ir.vidzy.app.feature.movies.single.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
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
fun MovieActionBar(
    modifier: Modifier = Modifier,
    onFavoriteClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Absolute.Center
    ) {
        ActionButton(
            icon = R.drawable.ic_share_button,
            text = R.string.single_share_video,
            onItemClick = onShareClick
        )

        Spacer(modifier = Modifier.width(12.dp))

        ActionButton(
            icon = R.drawable.ic_download,
            text = R.string.single_download_video,
            onItemClick = onDownloadClick
        )

        Spacer(modifier = Modifier.width(12.dp))

        ActionButton(
            icon = R.drawable.ic_not_like,
            text = R.string.single_add_to_favourite_video,
            onItemClick = onFavoriteClick
        )
    }
}

@Composable
private fun ActionButton(
    @DrawableRes icon: Int,
    @StringRes text: Int,
    onItemClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(80.dp)
            .clickable(onClick = onItemClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = VidzyTheme.colors.onPrimary,
            modifier = Modifier.size(32.dp)
        )

        Text(
            text = stringResource(text),
            style = VidzyTheme.typography.labelSmall,
            color = VidzyTheme.colors.textOnPrimary,
            modifier = Modifier.padding(top = 4.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
private fun MovieActionBarPreview() {
    ProvideVidzyTheme {
        Column {
            MovieActionBar(
                onFavoriteClick = {},
                onShareClick = {},
                onDownloadClick = {}
            )
        }
    }
}
package ir.vidzy.app.feature.search.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
internal fun SearchEmptyContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(R.drawable.bg_not_found_search),
            contentDescription = null,
            modifier = Modifier.size(170.dp),
        )
        Text(
            text = stringResource(R.string.home_activity_search_not_found),
            modifier = Modifier.padding(top = 9.dp),
            style =
                VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textOnPrimary,
                    textAlign = TextAlign.Center,
                ),
        )
    }
}

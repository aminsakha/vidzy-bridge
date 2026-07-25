package ir.vidzy.app.feature.movies.single.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
fun SuggestedTitle(
    modifier: Modifier = Modifier,
    onMoreClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onMoreClick),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = stringResource(R.string.single_related_video),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary
        )

        Row(
            modifier = Modifier,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.activity_profile_more_item),
                style = VidzyTheme.typography.labelMedium,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Icon(
                painter = painterResource(R.drawable.ic_more_items),
                contentDescription = null,
                tint = VidzyTheme.colors.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

    }
}

@Preview
@Composable
private fun SuggestedTitlePreview() {
    ProvideVidzyTheme {
        SuggestedTitle {}
    }
}
package ir.kidzyland.story.feature.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.story.R
import ir.kidzyland.core.ui.R as CoreR

@Composable
internal fun HomeHeader(
    onSearchClick: () -> Unit,
    onInteractiveStoriesClick: () -> Unit,
    onChallengeListClick: () -> Unit,
) {
    Box(Modifier.fillMaxWidth()) {
        // Reserved banner space; no banner UI or API yet.
        Spacer(Modifier
            .fillMaxWidth()
            .height(183.dp))
        val searchDescription = stringResource(R.string.search_action)
        ParandeIconButton(
            icon = CoreR.drawable.ic_parande_search,
            onClick = rememberParandeClickAfterPress(onSearchClick),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 23.dp, top = 24.dp)
                .semantics { contentDescription = searchDescription },
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Image(
            painterResource(R.drawable.home_feature_characters),
            stringResource(R.string.home_feature_characters),
            Modifier
                .weight(1f)
                .height(116.dp)
                .width(168.dp)
                .clickable(
                    role = Role.Button,
                    onClick = rememberParandeClickAfterPress(onChallengeListClick)
                ),
            contentScale = ContentScale.Fit,
        )

        Image(
            painterResource(R.drawable.home_feature_stories),
            stringResource(R.string.interactive_stories_title),
            Modifier
                .weight(1f)
                .height(111.dp)
                .width(168.dp)
                .clickable(
                    role = Role.Button,
                    onClick = rememberParandeClickAfterPress(onInteractiveStoriesClick),
                ),
            contentScale = ContentScale.Fit,
        )
    }
}

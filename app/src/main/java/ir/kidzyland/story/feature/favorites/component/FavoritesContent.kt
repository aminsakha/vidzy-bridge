package ir.kidzyland.story.feature.favorites.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.favorites.FavoritesContract.Action
import ir.kidzyland.core.ui.R as CoreUiR

@Composable
internal fun FavoritesContent(stories: LazyPagingItems<Story>, onAction: (Action) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            count = stories.itemCount,
            key = { index -> "${stories.peek(index)?.entityId}-$index" },
        ) { index ->
            stories[index]?.let { story ->
                FavoriteItemCard(
                    modifier = Modifier.animateItem(),
                    story = story,
                    onPlayClick = { onAction(Action.PlayClicked(story.entityId)) },
                    onDeleteClick = { onAction(Action.DeleteClicked(story)) },
                )
            }
        }
        val append = stories.loadState.append
        if (append is LoadState.Loading || append is LoadState.Error) {
            item(key = "append") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (append is LoadState.Loading) {
                        ParandeLoadingIndicator(Modifier.size(40.dp), showContainer = true)
                    } else {
                        ParandeButton(
                            text = stringResource(R.string.categories_retry),
                            onClick = stories::retry,
                            modifier = Modifier.width(163.dp),
                            size = ParandeButtonSize.Medium,
                            leadingIcon = CoreUiR.drawable.ic_parande_retry,
                        )
                    }
                }
            }
        }
    }
}

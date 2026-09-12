package ir.vidzy.app.feature.search.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.vidzy.app.R
import ir.vidzy.domain.model.Video

@Composable
internal fun SearchResultsGrid(
    itemCount: Int,
    itemKey: (Int) -> Any,
    itemAt: (Int) -> Video?,
    appendLoadState: LoadState,
    onRetry: () -> Unit,
    onResultClick: (Video) -> Unit,
    bottomContentPadding: Dp,
) {
    val columns =
        if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 4 else 2

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = bottomContentPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            count = itemCount,
            key = itemKey,
        ) { index ->
            itemAt(index)?.let { result ->
                SearchResultItem(result = result, onClick = { onResultClick(result) })
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            when (appendLoadState) {
                is LoadState.Loading ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        VidzyLoadingIndicator()
                    }

                is LoadState.Error ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        VidzyButton(
                            text = stringResource(R.string.Button_retry_text),
                            onClick = onRetry,
                            style = VidzyButtonStyle.Text.Tonal,
                            buttonSpec = VidzyButtonSpec.Medium,
                        )
                    }

                is LoadState.NotLoading -> Unit
            }
        }
    }
}


package ir.vidzy.tv.movie.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.VideoDetailItemList
import ir.vidzy.tv.common.component.loading.VideoItemLoadingShimmer
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.ext.PagingTvLazyRow
import ir.vidzy.tv.common.model.VideoModel
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SuggestedFilm(
    relativeVideos: MutableStateFlow<PagingData<VideoModel>>,
    onItemClick: (Long) -> Unit,
) {

    val pagingData = relativeVideos.collectAsLazyPagingItems()
    var isNoData by remember { mutableStateOf(false) }

    if (!isNoData) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = AbsoluteAlignment.Right,
            verticalArrangement = Arrangement.Top,
        ) {
            Text(
                text = stringResource(R.string.movie_detail_suggested_film_text),
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(top = 18.dp, start = 50.dp),
            )

            pagingData.PagingTvLazyRow(
                item = { serial, index, dataSize ->
                    VideoDetailItemList(
                        data = serial.toVideoItemModel(),
                        index = index,
                        dataSize = dataSize,
                        onFocusedItem = {},
                        onItemClick = onItemClick,
                    )
                },
                itemShimmer = { VideoItemLoadingShimmer() },
                errorItem = { isNoData = true },
                fullPageError = { isNoData = true },
            )
        }
    }
}

package ir.vidzy.tv.profile.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.common.component.VideoDetailItemList
import ir.vidzy.tv.common.component.model.VideoItemModel

@Composable
fun ProfileFavoriteList(
    data: List<VideoItemModel>,
    onFilmItemClick: (Long) -> Unit,
    onSerialItemClick: (Long) -> Unit,
    onSeasonItemClick: (Long) -> Unit,
) {

    if (data.isNotEmpty())
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = AbsoluteAlignment.Right) {
            Text(
                text = stringResource(R.string.profile_favorite_list_title_text),
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(start = 24.dp),
            )

            LazyRow {
                items(data.size) {
                    VideoDetailItemList(
                        data = data[it],
                        index = it,
                        startPadding = 24,
                        endPadding = 80,
                        dataSize = data.size,
                        onFocusedItem = {},
                        onItemClick = { id ->
                            when (data[it].type) {
                                ProductType.Serial -> onSerialItemClick(id)
                                ProductType.Season -> onSeasonItemClick(id)
                                else -> onFilmItemClick(id)
                            }
                        },
                    )
                }
            }
        }
}

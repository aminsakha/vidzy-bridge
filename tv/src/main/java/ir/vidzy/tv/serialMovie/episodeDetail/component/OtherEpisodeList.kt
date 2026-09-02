package ir.vidzy.tv.serialMovie.episodeDetail.component

import androidx.compose.foundation.layout.Arrangement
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
import ir.vidzy.tv.common.component.VideoDetailItemList
import ir.vidzy.tv.common.component.model.VideoItemModel

@Composable
fun OtherEpisodeList(episodeList: List<VideoItemModel>, onItemClick: (Long) -> Unit) {
    Column(horizontalAlignment = AbsoluteAlignment.Right, verticalArrangement = Arrangement.Top) {
        Text(
            text = stringResource(R.string.serial_detail_other_episode_text),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
            modifier = Modifier.padding(top = 18.dp, start = 50.dp),
        )

        LazyRow(Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp, top = 4.dp)) {
            items(episodeList.size) {
                VideoDetailItemList(
                    data = episodeList[it],
                    index = it,
                    dataSize = episodeList.size,
                    onFocusedItem = {},
                    onItemClick = onItemClick,
                )
            }
        }
    }
}

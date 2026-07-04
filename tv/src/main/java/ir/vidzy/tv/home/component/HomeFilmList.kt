package ir.vidzy.tv.home.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.tv.common.ext.fadingEdge
import ir.vidzy.tv.common.model.HomeGroupModel

@Composable
fun HomeFilmList(
    videoList: List<HomeGroupModel>,
    onItemGroupClick: (String) -> Unit,
    onItemFilmClick: (Long) -> Unit,
    onItemSerialClick: (Long) -> Unit,
    onItemCharacterClick: (String) -> Unit,
) {

    val topFade =
        Brush.verticalGradient(0f to Color.Transparent, 0.03f to VidzyTheme.colors.brandPrimary)

    LazyColumn(modifier = Modifier
        .padding(top = 4.dp)
        .fillMaxSize()
        .fadingEdge(topFade)) {
        items(videoList.size) {
            if (videoList[it].type != HomeProductType.Banners)
                HomeFilmListItem(
                    data = videoList[it],
                    onItemGroupClick = onItemGroupClick,
                    onItemFilmClick = onItemFilmClick,
                    onItemSerialClick = onItemSerialClick,
                    onItemCharacterClick = onItemCharacterClick,
                )
        }
    }
}

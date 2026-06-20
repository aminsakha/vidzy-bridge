package ir.vidzy.tv.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.common.component.VideoItemList
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.model.HomeGroupModel
import ir.vidzy.tv.common.navigation.Screen

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeFilmListItem(
    data: HomeGroupModel,
    onItemGroupClick: (String) -> Unit,
    onItemFilmClick: (Long) -> Unit,
    onItemSerialClick: (Long) -> Unit,
    onItemCharacterClick: (String) -> Unit,
) {

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = AbsoluteAlignment.Right,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (!data.isCharacterGroup())
                VidzyButton(
                    text = stringResource(R.string.home_more_item_text),
                    onClick = {},
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .tvFocusableScale()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                onItemGroupClick(
                                    handleItemGroupNavigationByType(data.type, data.getTags())
                                )
                            },
                    style = VidzyButtonStyle.Text.White,
                    buttonSpec = VidzyButtonSpec.Medium,
                    enabled = true,
                    trailingIcon = {
                        Image(
                            painter = painterResource(R.drawable.ic_more_items),
                            contentDescription = null,
                        )
                    },
                )

            Text(
                text = data.title,
                modifier = Modifier
                    .align(alignment = Alignment.CenterStart)
                    .padding(start = 24.dp),
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textOnPrimary,
            )
        }

        LazyRow(Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(bottom = 10.dp)
            .focusGroup()) {
            items(data.items.size) {
                VideoItemList(
                    data = data.items[it],
                    index = it,
                    dataSize = data.items.size,
                    onFocusedItem = {},
                    onItemClick = { id, type, title ->
                        when (type) {
                            ProductType.Serial -> onItemSerialClick(id)
                            ProductType.Character -> onItemCharacterClick(title)
                            else -> onItemFilmClick(id)
                        }
                    },
                )
            }
        }
    }
}

private fun handleItemGroupNavigationByType(type: HomeProductType, tags: List<String>): String =
    when (type) {
        HomeProductType.Films -> Screen.Movie.route
        HomeProductType.Serials -> Screen.SerialMovie.route
        else -> Screen.MoviesListByTag.withArg(tags)
    }

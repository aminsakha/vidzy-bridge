package ir.vidzy.tv.coreUi.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Dimens
import ir.vidzy.tv.coreUi.theme.ItemBorder
import ir.vidzy.tv.coreUi.theme.transparent


@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun VideoItemList(
    data: VideoItemModel,
    index: Int,
    dataSize: Int,
    startPadding: Int = 24,
    endPadding: Int = 24,
    onFocusedItem: (VideoItemModel) -> Unit,
    onItemClick: (Long, ProductType, String) -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }
    val isCharacter = data.type == ProductType.Character

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    Column(
        modifier = Modifier
            .padding(
                start = if (index == 0) startPadding.dp else 8.dp,
                end = if (index == dataSize - 1) endPadding.dp else 8.dp,
                top = 12.dp
            )
            .height(180.dp)
            .width(if (isCharacter) 125.dp else 200.dp)
            .onFocusChanged {
                if (it.isFocused)
                    onFocusedItem(data)
                isFocused = it.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onItemClick(
                    data.videoId,
                    data.type!!,
                    data.title
                )
            }
            .background(transparent),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        AsyncImage(
            model = data.image.createImageUrl(),
            placeholder = painterResource(R.drawable.ic_image_placeholder),
            contentDescription = null,
            modifier = Modifier
                .background(transparent)
                .height(120.dp)
                .clip(if (isCharacter) CircleShape else RoundedCornerShape(Dimens.cornerRadiusVideoItem))
                .border(
                    width = if (isFocused) 2.dp else 0.dp,
                    color = ItemBorder,
                    shape = if (isCharacter) CircleShape else RoundedCornerShape(Dimens.cornerRadiusVideoItem)
                ),
            contentScale = ContentScale.FillBounds
        )

        Text(
            text = data.title,
            modifier = Modifier
                .padding(top = 6.dp)
                .padding(horizontal = 6.dp),
            style = AppTextStyles.textWhiteCenterAlign,
        )
    }

}

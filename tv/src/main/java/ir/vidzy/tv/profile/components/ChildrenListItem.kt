package ir.vidzy.tv.profile.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.VerticalDivider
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
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.profile.components.model.ChildrenItemModel

@Composable
fun ChildrenListItem(
    data: ChildrenItemModel,
    isLastIndex: Boolean = false,
    onItemClick: (Long) -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        label = "scaleAnim"
    )

    val paddingRight by animateDpAsState(
        targetValue = if (isFocused) 16.dp else 0.dp,
        label = "padding"
    )

    Row(
        modifier = Modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth()
            .padding(horizontal = paddingRight)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onItemClick(data.id)
            },
        horizontalArrangement = Arrangement.Absolute.Right,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = data.name ?: "",
            style = AppTextStyles.textPurple
        )

        Spacer(
            modifier = Modifier.width(6.dp)
        )

        AsyncImage(
            model = data.avatar.createImageUrl(),
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_children_profile_place_holder),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.ic_children_profile_place_holder),
            modifier = Modifier
                .size(55.dp)
                .clip(RoundedCornerShape(100.dp))
        )

        if (!isLastIndex)
            VerticalDivider(
                thickness = 1.dp,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .background(Primary500)
                    .height(1.dp)
                    .fillMaxWidth(),
                color = Primary500
            )

    }

}
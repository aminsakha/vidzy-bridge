package ir.vidzy.tv.profile.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.createImageUrl
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.profile.components.model.ChildrenItemModel

@Composable
fun ChildrenListItem(
    data: ChildrenItemModel,
    isLastIndex: Boolean = false,
    onItemClick: (Long) -> Unit,
) {

    Row(
        modifier =
            Modifier
                .padding(vertical = 6.dp)
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .tvFocusableScale(1.05f)
                .noRippleClick { onItemClick(data.id) },
        horizontalArrangement = Arrangement.Absolute.Right,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = data.name ?: "",
            style = VidzyTheme.typography.titleSmall,
            color = VidzyTheme.colors.textBrand,
        )

        Spacer(modifier = Modifier.width(6.dp))

        AsyncImage(
            model = data.avatar.createImageUrl(),
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_children_profile_place_holder),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.ic_children_profile_place_holder),
            modifier = Modifier
                .size(55.dp)
                .clip(RoundedCornerShape(100.dp)),
        )

        if (!isLastIndex)
            VerticalDivider(
                thickness = 1.dp,
                modifier =
                    Modifier
                        .padding(vertical = 8.dp)
                        .background(VidzyTheme.colors.borderDefault)
                        .height(1.dp)
                        .fillMaxWidth(),
                color = VidzyTheme.colors.borderDefault,
            )
    }
}

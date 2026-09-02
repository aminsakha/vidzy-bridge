package ir.vidzy.tv.login.selectChild.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.createImageUrl
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.login.selectChild.component.model.SelectChildModel

@Composable
fun SelectChildItem(child: SelectChildModel, onSelectedChild: (ssoId: Long) -> Unit) {
    Column(
        modifier =
            Modifier
                .padding(14.dp)
                .tvFocusableScale()
                .noRippleClick {
                    onSelectedChild(child.ssoId)
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = child.avatar.createImageUrl(),
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_children_profile_place_holder),
            error = painterResource(R.drawable.ic_children_profile_place_holder),
            modifier =
                Modifier
                    .size(65.dp)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .border(1.dp, VidzyTheme.colors.brandPrimary, RoundedCornerShape(100.dp))
                    .padding(1.dp)
                    .border(1.5.dp, VidzyTheme.colors.onPrimary, RoundedCornerShape(100.dp)),
        )

        child.name?.let {
            Text(
                text = it,
                style = VidzyTheme.typography.caption,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

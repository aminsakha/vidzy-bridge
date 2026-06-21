package ir.vidzy.tv.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.model.AboutVidzyItemModel

@Composable
fun ProfileAboutVidzyItem(data: AboutVidzyItemModel, onItemClick: (Int) -> Unit) {

    Row(
        modifier = Modifier
            .tvFocusableScale()
            .noRippleClick { onItemClick(data.id) },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(data.icon),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = stringResource(data.title),
            style = VidzyTheme.typography.titleSmall,
            color = VidzyTheme.colors.textBrand,
        )
    }
}

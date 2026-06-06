package ir.kidzyland.core.ui.components.button

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults.buttonColors

@Composable
fun ParandeIconButton(
    onClick: () -> Unit,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    buttonSpec: ParandeButtonSpec,
    style: ParandeButtonStyle.Icon,
    enabled: Boolean = true,
) {
    val buttonColors = buttonColors(style = style, enabled = enabled)

    Box(
        modifier =
            modifier
                .height(buttonSpec.buttonHeight)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(buttonSpec.iconHeight),
            painter = painterResource(icon),
            contentDescription = "",
            tint = buttonColors.contentColor,
        )
    }
}

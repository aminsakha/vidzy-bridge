package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.VidzyButtonDefaults.buttonColors

@Composable
fun VidzyIconButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    buttonSpec: VidzyButtonSpec = VidzyButtonSpec.Giant,
    style: VidzyButtonStyle.Icon = VidzyButtonStyle.Icon.Primary,
    enabled: Boolean = true,
) {
    val colors = buttonColors(style = style, enabled = enabled)
    val shape = RoundedCornerShape(buttonSpec.iconButtonRadius)

    Box(
        modifier =
            modifier
                .size(buttonSpec.iconButtonSize)
                .then(
                    if (colors.hasShadow) {
                        Modifier.shadow(
                            elevation = 4.dp,
                            shape = shape,
                            ambientColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.2f),
                            spotColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.2f),
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(shape)
                .background(colors.background, shape)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
            Box(
                modifier = Modifier.size(buttonSpec.iconButtonIconSize),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }
    }
}

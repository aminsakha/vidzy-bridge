package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.VidzyButtonDefaults.buttonColors
import ir.kidzyland.core.ui.extensions.conditional

@Composable
fun VidzyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: VidzyButtonStyle = VidzyButtonStyle.Text.Filled.Primary,
    buttonSpec: VidzyButtonSpec = VidzyButtonSpec.Giant,
    buttonWidth: Dp = buttonSpec.buttonWidth,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = buttonColors(style = style, enabled = enabled)
    val shape = RoundedCornerShape(buttonSpec.buttonRadius)

    Row(
        modifier =
            modifier
                .width(buttonWidth)
                .height(buttonSpec.buttonHeight)
                .conditional(colors.hasShadow) {
                    shadow(
                        elevation = 4.dp,
                        shape = shape,
                        ambientColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.2f),
                        spotColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.2f),
                    )
                }
                .clip(shape)
                .background(colors.background, shape)
                .conditional(colors.borderWidth > 0.dp) {
                    border(colors.borderWidth, colors.borderColor, shape)
                }
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
            leadingIcon?.let {
                Box(
                    modifier = Modifier.size(buttonSpec.buttonIconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    it()
                }
            }

            if (text.isNotBlank()) {
                Text(
                    modifier = Modifier.padding(horizontal = 2.dp),
                    text = text,
                    style =
                        buttonSpec.textStyle.copy(
                            color = colors.contentColor,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 1,
                )
            }

            trailingIcon?.let {
                Box(
                    modifier = Modifier.size(buttonSpec.buttonIconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    it()
                }
            }
        }
    }
}

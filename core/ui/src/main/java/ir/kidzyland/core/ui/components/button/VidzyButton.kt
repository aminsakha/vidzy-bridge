package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.VidzyButtonDefaults.buttonColors

@Composable
fun VidzyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: VidzyButtonStyle.Text = VidzyButtonStyle.Text.Filled.Primary,
    buttonSpec: VidzyButtonSpec = VidzyButtonSpec.Giant,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = buttonColors(style = style, enabled = enabled)
    val shape = RoundedCornerShape(buttonSpec.buttonRadius)

    Row(
        modifier =
            modifier
                .width(buttonSpec.buttonWidth)
                .height(buttonSpec.buttonHeight)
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
                .then(
                    if (colors.borderWidth > 0.dp) {
                        Modifier.border(colors.borderWidth, colors.borderColor, shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = 24.dp),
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
                    modifier = Modifier.padding(horizontal = 8.dp),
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

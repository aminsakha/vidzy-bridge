package ir.kidzyland.core.ui.components.button

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults.buttonColors
import ir.kidzyland.core.ui.extensions.conditional


@Composable
fun ParandeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ParandeButtonStyle,
    buttonSpec: ParandeButtonSpec,
    enabled: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes centeredIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
) {
    val buttonColors = buttonColors(style = style, enabled = enabled)
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .height(buttonSpec.buttonHeight)
            .conditional(condition = buttonColors.hasShadow) {
                dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = 4.dp,
                        spread = 0.dp,
                        color = Color.Black.copy(alpha = 0.25f),
                        offset = DpOffset(x = 0.dp, y = 4.dp),
                    ),
                )
            }
            .clip(shape)
            .background(buttonColors.background, shape)
            .border(2.dp, buttonColors.borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingIcon?.let {
            Icon(
                modifier = Modifier.size(12.dp),
                painter = painterResource(it),
                contentDescription = "",
                tint = buttonColors.contentColor
            )
        }

        centeredIcon?.let {
            Icon(
                modifier = Modifier.size(buttonSpec.iconHeight),
                painter = painterResource(it),
                contentDescription = "",
                tint = buttonColors.contentColor
            )
        }

        if (text.isNotBlank())
            Text(
                text = text,
                style =
                    buttonSpec.textStyle
                        .copy(color = buttonColors.contentColor, textAlign = TextAlign.Center),
                maxLines = 1,
            )

        trailingIcon?.let {
            Icon(
                modifier = Modifier.size(12.dp),
                painter = painterResource(it),
                contentDescription = "",
                tint = buttonColors.contentColor
            )
        }
    }
}

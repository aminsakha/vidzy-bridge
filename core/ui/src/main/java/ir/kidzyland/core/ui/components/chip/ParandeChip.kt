package ir.kidzyland.core.ui.components.chip

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonContainer
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeChipType {
    Label,
    Error,
    Success,
    Info,
}

enum class ParandeChipSize {
    Medium,
    Small,
}

@Composable
fun ParandeChip(
    text: String,
    modifier: Modifier = Modifier,
    type: ParandeChipType = ParandeChipType.Label,
    size: ParandeChipSize = ParandeChipSize.Medium,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    onLeadingIconClick: (() -> Unit)? = null,
    onTrailingIconClick: (() -> Unit)? = null,
) {
    val colors =
        ParandeButtonDefaults.colors(
            style = ParandeButtonStyle.Filled,
            color =
                when (type) {
                    ParandeChipType.Label -> ParandeButtonColor.Primary
                    ParandeChipType.Error -> ParandeButtonColor.Error
                    ParandeChipType.Success -> ParandeButtonColor.Success
                    ParandeChipType.Info -> ParandeButtonColor.Tertiary
                },
            enabled = true,
        )
    val textStyle =
        when (size) {
            ParandeChipSize.Medium -> ParandeTheme.typography.labelSmall
            ParandeChipSize.Small -> ParandeTheme.typography.overlineSmall
        }

    Box(modifier = modifier.height(if (size == ParandeChipSize.Medium) 24.dp else 20.dp)) {
        ParandeButtonContainer(
            modifier = Modifier.matchParentSize(),
            shape = RoundedCornerShape(6.dp),
            colors = colors,
            hasBorder = true,
        )
        Row(
            modifier = Modifier.fillMaxHeight().padding(start = 5.dp, end = 5.dp, bottom = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.let {
                ParandeChipIcon(it, size, colors.content, onLeadingIconClick)
            }
            BasicText(
                text = text,
                modifier = Modifier.weight(1f, fill = false).basicMarquee(),
                style = textStyle.copy(color = colors.content),
                maxLines = 1,
            )
            trailingIcon?.let {
                ParandeChipIcon(it, size, colors.content, onTrailingIconClick)
            }
        }
    }
}

@Composable
private fun ParandeChipIcon(
    @DrawableRes icon: Int,
    size: ParandeChipSize,
    tint: Color,
    onClick: (() -> Unit)?,
) {
    Image(
        painter = painterResource(icon),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier =
            Modifier
                .requiredSize(if (size == ParandeChipSize.Medium) 24.dp else 16.dp)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    },
                ),
    )
}

@Preview(showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun ParandeChipPreview() {
    ProvideParandeTheme {
        Column(
            modifier = Modifier.background(ParandeTheme.colors.surfaceCard).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ParandeChipType.entries.forEach { type ->
                repeat(4) { icons ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ParandeChipSize.entries.forEach { size ->
                            val icon =
                                if (size == ParandeChipSize.Medium) {
                                    R.drawable.ic_parande_chip_cross_medium
                                } else {
                                    R.drawable.ic_parande_chip_cross_small
                                }
                            ParandeChip(
                                text = "تموم شده",
                                type = type,
                                size = size,
                                leadingIcon = icon.takeIf { icons == 1 || icons == 3 },
                                trailingIcon = icon.takeIf { icons == 2 || icons == 3 },
                                onTrailingIconClick = if (icons == 3) ({}) else null,
                            )
                        }
                    }
                }
            }
        }
    }
}

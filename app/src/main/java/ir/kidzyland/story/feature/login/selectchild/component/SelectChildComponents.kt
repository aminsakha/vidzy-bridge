package ir.kidzyland.story.feature.login.selectchild.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.avatar.ParandeAvatar
import ir.kidzyland.core.ui.components.avatar.ParandeAvatarSize
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.feature.login.selectchild.SelectChildContract

@Composable
internal fun SelectChildItem(
    child: SelectChildContract.AuthorizedChildUiModel,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val ringColor = ParandeTheme.colors.tertiary
    val selectionTransition =
        updateTransition(targetState = isSelected, label = "SelectChildSelection")
    val ringScale by
        selectionTransition.animateFloat(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            },
            label = "SelectChildRingScale",
        ) { selected ->
            if (selected) 1f else 0.88f
        }
    val ringAlpha by
        selectionTransition.animateFloat(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "SelectChildRingAlpha",
        ) { selected ->
            if (selected) 1f else 0f
        }
    val textStyleProgress by
        selectionTransition.animateFloat(
            transitionSpec = { tween(durationMillis = 150) },
            label = "SelectChildTextStyle",
        ) { selected ->
            if (selected) 1f else 0f
        }

    Column(
        modifier = Modifier.width(72.dp).clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier.size(72.dp)
                    .drawBehind {
                        drawCircle(
                            color = ringColor.copy(alpha = ringAlpha),
                            radius = size.minDimension / 2f * ringScale,
                        )
                    },
            contentAlignment = Alignment.Center,
        ) {
            ParandeAvatar(
                size = ParandeAvatarSize.Giant,
                imageModel = child.avatar,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = child.name,
            modifier = Modifier.fillMaxWidth(),
            style =
                lerp(
                    ParandeTheme.typography.bodyLarge,
                    ParandeTheme.typography.titleMedium,
                    textStyleProgress,
                ),
            color = ParandeTheme.colors.textBrand,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal val previewChildren =
    listOf(
        SelectChildContract.AuthorizedChildUiModel(1, "پارسا", null),
        SelectChildContract.AuthorizedChildUiModel(2, "سارا", null),
        SelectChildContract.AuthorizedChildUiModel(3, "آراد", null),
        SelectChildContract.AuthorizedChildUiModel(4, "رها", null),
        SelectChildContract.AuthorizedChildUiModel(5, "سام", null),
    )


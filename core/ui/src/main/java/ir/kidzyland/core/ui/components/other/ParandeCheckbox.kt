package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme

enum class ParandeCheckboxState {
    Default,
    Error,
    Success,
    Disabled,
}

@Composable
fun ParandeCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    state: ParandeCheckboxState = ParandeCheckboxState.Default,
    onClick: (() -> Unit)? = null,
) {
    val color = state.checkboxColor()

    Box(
        modifier =
            modifier
                .size(24.dp)
                .clickable(enabled = onClick != null && state != ParandeCheckboxState.Disabled) {
                    onClick?.invoke()
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (checked) color else Color.Transparent)
                    .border(1.dp, color, RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    drawLine(
                        color = Color.White,
                        start = Offset(size.width * 0.18f, size.height * 0.52f),
                        end = Offset(size.width * 0.42f, size.height * 0.74f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(size.width * 0.42f, size.height * 0.74f),
                        end = Offset(size.width * 0.84f, size.height * 0.26f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParandeCheckboxState.checkboxColor(): Color =
    when (this) {
        ParandeCheckboxState.Default -> ParandeTheme.colors.brandPrimary
        ParandeCheckboxState.Error -> ParandeTheme.colors.error
        ParandeCheckboxState.Success -> ParandeTheme.colors.success
        ParandeCheckboxState.Disabled -> ParandeTheme.colors.textDisable
    }

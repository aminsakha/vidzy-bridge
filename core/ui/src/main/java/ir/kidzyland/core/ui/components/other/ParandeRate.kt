package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ParandeRate(
    modifier: Modifier = Modifier,
    count: Int = 5,
    selectedCount: Int = 0,
    onClick: (() -> Unit)? = null,
) {
    val safeCount = count.coerceAtLeast(0)
    val safeSelectedCount = selectedCount.coerceIn(0, safeCount)

    Row(
        modifier = modifier.clickable(enabled = onClick != null) { onClick?.invoke() },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(safeCount) { index ->
            ParandeStar(
                progress = if (index < safeSelectedCount) 1f else 0f,
                size = ParandeStarSize.Medium,
            )
        }
    }
}

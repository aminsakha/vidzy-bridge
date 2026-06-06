package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.theme.ParandeTheme

enum class ParandeBadgeState {
    Default,
    Error,
    Success,
}

@Composable
fun ParandeBadge(
    text: String,
    modifier: Modifier = Modifier,
    state: ParandeBadgeState = ParandeBadgeState.Default,
) {
    Box(
        modifier =
            modifier
                .width(90.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(state.badgeBackground(), RoundedCornerShape(9999.dp))
                .border(1.dp, state.badgeColor(), RoundedCornerShape(9999.dp))
                .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style =
                ParandeTheme.typography.labelSmall.copy(
                    color = state.badgeColor(),
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ParandeBadgeState.badgeColor(): Color =
    when (this) {
        ParandeBadgeState.Default -> ParandeTheme.colors.textBrand
        ParandeBadgeState.Error -> ParandeTheme.colors.error
        ParandeBadgeState.Success -> ParandeTheme.colors.success
    }

@Composable
private fun ParandeBadgeState.badgeBackground(): Color =
    when (this) {
        ParandeBadgeState.Default -> ParandeTheme.colors.surfaceCardContainer
        ParandeBadgeState.Error -> ParandeTheme.colors.errorContainer
        ParandeBadgeState.Success -> ParandeTheme.colors.successContainer
    }

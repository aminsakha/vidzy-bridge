package ir.kidzyland.core.ui.components.banner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
fun ParandeImageBottomFade(modifier: Modifier = Modifier, height: Dp = 24.dp) {
    val bottomGradientColor = ParandeTheme.colors.surfaceBackground
    val brush = remember(bottomGradientColor) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                bottomGradientColor.copy(alpha = 0.35f),
                bottomGradientColor.copy(alpha = 0.75f),
                bottomGradientColor,
            ),
        )
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .background(brush),
    )
}

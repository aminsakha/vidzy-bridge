package ir.kidzyland.core.ui.components.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun VidzyLoadingOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.backgroundBrand.copy(alpha = 0.48f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        VidzyLoadingIndicator(isLoading = true, contained = true)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VidzyLoadingIndicator(
    modifier: Modifier = Modifier,
    isLoading: Boolean=true,
    indicatorColor: Color = VidzyTheme.colors.brandPrimary,
    containerColor: Color = VidzyTheme.colors.onPrimary,
    contained: Boolean = false
) {
    if (isLoading) {
        if (contained)
            ContainedLoadingIndicator(
                modifier = modifier.size(64.dp),
                containerColor = containerColor,
                indicatorColor = indicatorColor
            )
        else
            LoadingIndicator(modifier = modifier.size(64.dp), color = indicatorColor)
    }
}

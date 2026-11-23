package ir.kidzyland.core.ui.components.story

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeFullScreenLoading
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
fun StoriesContent(
    title: String,
    isLoading: Boolean,
    hasError: Boolean,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes backIcon: Int?,
    content: @Composable () -> Unit,
) {
    Box(modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)) {
        Crossfade(
            targetState = isLoading to hasError,
            modifier = Modifier.fillMaxSize(),
            label = "StoriesContentState",
        ) { (loading, error) ->
            Box(Modifier.fillMaxSize().condition(!error) { padding(top = 96.dp) }) {
                when {
                    error -> ParandeFullScreenError(onRetryClick = onRetryClick)
                    loading -> ParandeFullScreenLoading()
                    else -> content()
                }
            }
        }
        ParandeTopBar(
            isLoading = isLoading,
            title = title,
            actionOneIcon = backIcon,
            onActionOneClick = if (backIcon != null) rememberParandeClickAfterPress(onBackClick) else null,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
        )
    }
}

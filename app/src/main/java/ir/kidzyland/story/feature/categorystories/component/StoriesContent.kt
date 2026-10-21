package ir.kidzyland.story.feature.categorystories.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun StoriesContent(
    title: String,
    isLoading: Boolean,
    hasError: Boolean,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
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
                    loading -> CategoryStoriesLoading()
                    else -> content()
                }
            }
        }
        ParandeTopBar(
            title = title,
            actionOneIcon = R.drawable.ic_login_back.takeIf { showBackButton },
            onActionOneClick = if (showBackButton) rememberParandeClickAfterPress(onBackClick) else null,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)
                .condition(isLoading) { blur(3.dp) },
        )
    }
}

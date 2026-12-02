package ir.kidzyland.core.ui.components.story

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeFullScreenLoading
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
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
    Column(modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)) {
        ParandeTopBar(
            isLoading = isLoading,
            title = title,
            actionOneIcon = backIcon,
            onActionOneClick = if (backIcon != null) rememberParandeClickAfterPress(onBackClick) else null,
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
        )
        Crossfade(
            targetState = isLoading to hasError,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "StoriesContentState",
        ) { (loading, error) ->
            when {
                error -> ParandeFullScreenError(onRetryClick = onRetryClick)
                loading -> ParandeFullScreenLoading()
                else -> content()
            }
        }
    }
}

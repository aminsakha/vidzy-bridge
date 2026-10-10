package ir.kidzyland.core.ui.components.button

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults.colors

@Composable
fun ParandeIconButton(
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ParandeButtonStyle = ParandeButtonStyle.Filled,
    color: ParandeButtonColor = ParandeButtonColor.Primary,
    size: ParandeButtonSize = ParandeButtonSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    iconGlyphSize: Dp = size.iconGlyphSize,
    animateIconChanges: Boolean = false,
) {
    val buttonColors = colors(style = style, color = color, enabled = enabled)
    val containerColor by animateColorAsState(buttonColors.container, label = "iconButtonContainer")

    // Removed direct read of `contentDescription` property getter inside semantics block which caused UnsupportedOperationException at runtime
    ParandeButtonSurface(
        modifier = modifier.size(size.height),
        style = style,
        size = size,
        colors = buttonColors.copy(container = containerColor),
        enabled = enabled,
        loading = loading,
        contentPadding = PaddingValues(horizontal = size.iconButtonHorizontalPadding),
        onClick = onClick,
    ) {
        AnimatedContent(
            targetState = icon.takeUnless { loading },
            modifier = Modifier.size(size.iconSize),
            contentAlignment = Alignment.Center,
            transitionSpec = {
                if (animateIconChanges) {
                    ((fadeIn(tween(180)) + scaleIn(tween(180, easing = FastOutSlowInEasing), initialScale = 0.9f))
                        togetherWith
                        (fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.9f))).using(null)
                } else {
                    (EnterTransition.None togetherWith ExitTransition.None).using(null)
                }
            },
            label = "ParandeIconButtonContent",
        ) { currentIcon ->
            if (currentIcon == null) {
                ParandeButtonLoadingIndicator(size = size, color = buttonColors.content)
            } else {
                ParandeButtonIcon(icon = currentIcon, size = size, tint = buttonColors.content, glyphSize = iconGlyphSize)
            }
        }
    }
}

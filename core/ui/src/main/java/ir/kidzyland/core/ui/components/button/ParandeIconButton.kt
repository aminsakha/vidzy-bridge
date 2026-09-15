package ir.kidzyland.core.ui.components.button

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
) {
    val buttonColors = colors(style = style, color = color, enabled = enabled)

    // Removed direct read of `contentDescription` property getter inside semantics block which caused UnsupportedOperationException at runtime
    ParandeButtonSurface(
        modifier = modifier.size(size.height),
        style = style,
        size = size,
        colors = buttonColors,
        enabled = enabled,
        loading = loading,
        contentPadding = PaddingValues(horizontal = size.iconButtonHorizontalPadding),
        onClick = onClick,
    ) {
        if (loading) {
            ParandeButtonLoadingIndicator(size = size, color = buttonColors.content)
        } else {
            ParandeButtonIcon(icon = icon, size = size, tint = buttonColors.content)
        }
    }
}

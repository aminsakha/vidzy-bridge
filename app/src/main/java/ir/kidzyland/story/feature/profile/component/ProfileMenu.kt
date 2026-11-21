package ir.kidzyland.story.feature.profile.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun ProfileMenu(
    onAboutUs: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onLogout: (() -> Unit)?,
    accountActionInProgress: Boolean,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val safeTop = with(LocalDensity.current) { WindowInsets.safeDrawing.getTop(this).toDp() }

    Box(
        modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(start = 24.dp, top = maxOf(24.dp, safeTop)),
    ) {
        val menuLabel = stringResource(R.string.profile_menu)
        ParandeIconButton(
            icon = R.drawable.ic_profile_menu,
            onClick = { expanded = true },
            enabled = !accountActionInProgress,
            loading = accountActionInProgress,
            iconGlyphSize = 24.dp,
            modifier = Modifier.semantics { contentDescription = menuLabel },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = 168.dp),
            offset = DpOffset(0.dp, 8.dp),
            shape = RoundedCornerShape(10.dp),
            containerColor = ParandeTheme.colors.surface,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, ParandeTheme.colors.borderVariant),
        ) {
            ProfileMenuItem(R.drawable.ic_profile_menu_about, R.string.login_about) {
                expanded = false
                onAboutUs()
            }
            ProfileMenuItem(R.drawable.ic_profile_menu_privacy, R.string.info_privacy_title) {
                expanded = false
                onPrivacyPolicy()
            }
            if (onLogout != null) {
                ProfileMenuItem(R.drawable.ic_profile_menu_exit, R.string.profile_logout) {
                    expanded = false
                    onLogout()
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(@DrawableRes icon: Int, @StringRes label: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        onClick = onClick,
        text = { Text(stringResource(label), style = ParandeTheme.typography.labelSmall) },
        shape = RoundedCornerShape(8.dp),
        leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
        colors = MenuDefaults.itemColors(
            textColor = ParandeTheme.colors.textBrand,
            leadingIconColor = ParandeTheme.colors.brandPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
    )
}

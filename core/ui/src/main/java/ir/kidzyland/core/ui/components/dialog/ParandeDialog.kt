package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.kidzyland.core.ui.components.button.ParandeButtonContainer
import ir.kidzyland.core.ui.components.button.ResolvedParandeButtonColors
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
fun ParandeDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(Modifier.padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
            Box(modifier.widthIn(max = 312.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                ParandeButtonContainer(
                    shape = RoundedCornerShape(10.dp),
                    colors = ResolvedParandeButtonColors(
                        container = ParandeTheme.colors.surface,
                        content = ParandeTheme.colors.textBrand,
                        border = ParandeTheme.colors.borderDefault,
                    ),
                    hasBorder = true,
                    modifier = Modifier.matchParentSize(),
                )
                content()
            }
        }
    }
}

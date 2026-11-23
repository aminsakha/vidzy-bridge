package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
fun TreasuryComingSoonDialog(onDismiss: () -> Unit) {
    ParandeDialog(onDismissRequest = onDismiss, modifier = Modifier.widthIn(max = 270.dp)) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        val verticalOffset = with(LocalDensity.current) { (-76.dp).roundToPx() }
        SideEffect {
            window?.setDimAmount(0f)
            window?.let {
                if (it.attributes.y != verticalOffset) {
                    it.attributes = it.attributes.apply { y = verticalOffset }
                }
            }
        }

        Box(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 24.dp,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(Modifier.size(53.dp, 55.dp), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.parande_treasury_diamond),
                        contentDescription = null,
                        modifier = Modifier.wrapContentSize(unbounded = true).size(88.dp),
                    )
                }
                Box(Modifier.heightIn(min = 54.dp), contentAlignment = Alignment.Center) {
                    BasicText(
                        text = stringResource(R.string.treasury_coming_soon),
                        style = ParandeTheme.typography.titleLarge.copy(
                            color = ParandeTheme.colors.onSurface,
                            textAlign = TextAlign.Center,
                        ),
                    )
                }
            }
            val closeLabel = stringResource(R.string.treasury_dialog_close)
            ParandeIconButton(
                icon = R.drawable.ic_parande_dialog_close,
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 15.dp, end = 15.dp)
                    .semantics { contentDescription = closeLabel },
                style = ParandeButtonStyle.Outline,
                size = ParandeButtonSize.Tiny,
                iconGlyphSize = 9.83333.dp,
            )
        }
    }
}

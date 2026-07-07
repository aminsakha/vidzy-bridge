package ir.vidzy.tv.common.component.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun FeatureDisableDialog(
    title: String = stringResource(R.string.feature_disabled_dialog_text),
    buttonText: String = stringResource(R.string.ok),
    onDismissRequest: () -> Unit
) {
    VidzyDialog(
        size = VidzyDialogSize.Large,
        sizeMode = DialogSizeMode.WrapHeight,
        onDismissRequest = onDismissRequest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = title,
                style = VidzyTheme.typography.titleLarge,
                color = VidzyTheme.colors.textBrand,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 24.dp)
            )

            Spacer(modifier = Modifier.height(34.dp))

            VidzyButton(
                text = buttonText,
                onClick = onDismissRequest,
                style = VidzyButtonStyle.Text.Filled.Primary,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .tvFocusableScale()
            )
        }
    }
}

@Preview
@Composable
private fun FeatureDisableDialogPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.brandPrimary)
        ) {
            FeatureDisableDialog {}
        }
    }
}
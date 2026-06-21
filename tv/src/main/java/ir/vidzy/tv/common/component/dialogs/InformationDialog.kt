package ir.vidzy.tv.common.component.dialogs

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun InformationDialog(
    @DrawableRes image: Int? = null,
    @StringRes title: Int? = null,
    @StringRes description: Int,
    @StringRes buttonText: Int = R.string.home_more_item_text,
    onDismiss: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
) {
    VidzyDialog(
        onDismissRequest = { onDismiss?.invoke() },
        size = VidzyDialogSize.Giant,
        sizeMode = DialogSizeMode.WrapHeight,
    ) {
        Column(
            modifier = Modifier
                .padding(bottom = 18.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_close_purple),
                contentDescription = null,
                modifier =
                    Modifier
                        .tvFocusableScale(1.15f)
                        .noRippleClick { onDismiss?.invoke() }
                        .align(AbsoluteAlignment.Left)
                        .padding(top = 10.dp, end = 10.dp, start = 10.dp),
            )

            Spacer(modifier = Modifier.height(4.dp))

            title?.let {
                Text(
                    text = stringResource(it),
                    style = VidzyTheme.typography.titleLarge,
                    color = VidzyTheme.colors.brandPrimary,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = stringResource(description),
                style = VidzyTheme.typography.bodyLarge,
                color = VidzyTheme.colors.brandPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            image?.let {
                Image(
                    painter = painterResource(id = it),
                    contentDescription = null,
                    modifier = Modifier.size(150.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            onConfirm?.let {
                VidzyButton(
                    text = stringResource(buttonText),
                    modifier = Modifier
                        .tvFocusableScale()
                        .noRippleClick { it() },
                    buttonSpec = VidzyButtonSpec.Medium,
                    onClick = { it() },
                )
            }
        }
    }
}

@Preview(device = "id:tv_4k")
@Composable
private fun InformationDialogPreview() {
    ProvideVidzyTheme {
        Column(Modifier
            .fillMaxSize()
            .background(VidzyTheme.colors.brandPrimary)) {
            InformationDialog(
                image = R.drawable.ic_no_data,
                title = R.string.dialog_download_try_again,
                description = R.string.dialog_download_description_text,
                onConfirm = {},
            )
        }
    }
}

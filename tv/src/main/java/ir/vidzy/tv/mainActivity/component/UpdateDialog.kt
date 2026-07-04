package ir.vidzy.tv.mainActivity.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun UpdateDialog(newFeatures: List<String>, onUpdateClick: () -> Unit, onDeniedClick: () -> Unit) {

    VidzyDialog(
        modifier = Modifier,
        onDismissRequest = { onDeniedClick() },
        size = VidzyDialogSize.Giant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier,
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.dialog_update_app_default_title),
                    style = VidzyTheme.typography.titleLarge,
                    color = VidzyTheme.colors.brandPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp),
                )

                Text(
                    text = stringResource(R.string.dialog_update_app_default_description),
                    style = VidzyTheme.typography.bodyMedium,
                    color = VidzyTheme.colors.brandPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            LazyColumn(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)) {
                items(newFeatures.size) {
                    Text(
                        text = newFeatures[it],
                        style = VidzyTheme.typography.labelMedium,
                        color = VidzyTheme.colors.brandPrimary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                VidzyButton(
                    text = stringResource(R.string.dialog_update_app_default_denied_button),
                    modifier = Modifier
                        .tvFocusableScale()
                        .noRippleClick { onDeniedClick() },
                    style = VidzyButtonStyle.Text.Tonal,
                    buttonSpec = VidzyButtonSpec.Medium,
                    onClick = { onDeniedClick() },
                )

                VidzyButton(
                    text = stringResource(R.string.dialog_update_app_default_accept_button),
                    modifier = Modifier
                        .tvFocusableScale()
                        .noRippleClick { onUpdateClick() },
                    buttonSpec = VidzyButtonSpec.Medium,
                    onClick = { onUpdateClick() },
                )
            }
        }
    }
}

@Preview(device = "id:tv_4k")
@Composable
private fun UpdateDialogPreview() {
    ProvideVidzyTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            UpdateDialog(
                newFeatures =
                    listOf(
                        "اضافه شدن چالش",
                        "بهبود پلیر",
                        "بهبود نویگیشن آیتم ها",
                        "اضافه شدن اشتراک",
                        "کلیکیبل شدن بنر ها",
                        "اضافه شدن نمایش تبلیغ در پلیر",
                        "امکان زدن به قسمت یا فیلم بعدی از طریق پلیر",
                        "بهبود پروفایل",
                        "بهبود دانلودها",
                        "اضافه شدن سرچ",
                        "رفع باگ های گزارش شده",
                        "اضافه شدن نمایش تبلیغ در پلیر",
                        "امکان زدن به قسمت یا فیلم بعدی از طریق پلیر",
                        "بهبود پروفایل",
                        "بهبود دانلودها",
                        "اضافه شدن سرچ",
                        "رفع باگ های گزارش شده",
                    ),
                onUpdateClick = {},
                onDeniedClick = {},
            )
        }
    }
}

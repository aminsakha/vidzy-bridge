package ir.kidzyland.core.ui.components.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun VidzyCommonDialog(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleStyle: TextStyle = VidzyTheme.typography.titleMedium,
    description: String? = null,
    descriptionStyle: TextStyle = VidzyTheme.typography.titleSmall,
    confirmButtonText: String? = null,
    deniedButtonText: String? = null,
    size: VidzyDialogSize = VidzyDialogSize.Small,
    sizeMode: DialogSizeMode = DialogSizeMode.Fixed,
    onDismissRequest: (() -> Unit)? = null,
    onConfirmClick: (() -> Unit)? = null,
    onDeniedClick: (() -> Unit)? = null,
    content: @Composable (() -> Unit)? = null,
) {
    VidzyDialog(
        modifier = modifier,
        size = size,
        sizeMode = sizeMode,
        onDismissRequest = onDismissRequest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                VidzyIconButton(
                    modifier = Modifier.align(Alignment.Start),
                    onClick = { onDismissRequest?.invoke() },
                    icon = {
                        Image(
                            painter = painterResource(R.drawable.ic_vidzy_close),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    buttonSpec = VidzyButtonSpec.Tiny,
                    style = VidzyButtonStyle.Icon.NoBack
                )

                title?.let {
                    Text(
                        text = it,
                        style = titleStyle.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                description?.let {
                    Text(
                        text = it,
                        style = descriptionStyle.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand,
                        modifier = Modifier.padding(top = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            content?.let {
                content()
            }

            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                deniedButtonText?.let {
                    VidzyButton(
                        text = it,
                        onClick = { onDeniedClick?.invoke() },
                        style = VidzyButtonStyle.Text.Tonal,
                        buttonSpec = VidzyButtonSpec.Medium,
                        modifier = Modifier
                            .weight(1f)
                            .wrapContentWidth()
                    )
                }

                if (confirmButtonText.isNullOrBlank().not() && deniedButtonText.isNullOrBlank()
                        .not()
                )
                    Spacer(modifier = Modifier.width(24.dp))

                confirmButtonText?.let {
                    VidzyButton(
                        text = it,
                        onClick = { onConfirmClick?.invoke() },
                        style = VidzyButtonStyle.Text.Filled.Primary,
                        buttonSpec = VidzyButtonSpec.Medium,
                        modifier = Modifier
                            .weight(1f)
                            .wrapContentWidth()
                    )
                }
            }

        }
    }
}

@Preview
@Composable
private fun VidzyCommonDialogPreview() {
    ProvideVidzyTheme {
        VidzyCommonDialog(
            title = "ویدزی رو دوست داری؟",
            description = "نظرت رو درباره ویدزی با امتیاز بهمون نشون بده.نظرت رو درباره ویدزی با امتیاز بهمون نشون بده.",
            confirmButtonText = "باشه",
            deniedButtonText = "فعلا نه"
        ) {
        }
    }
}
package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1300, widthDp = 1000)
@Composable
private fun VidzyButtonMatrixPreview() {
    ProvideVidzyTheme {
        val filledButtonStyles =
            listOf(
                VidzyButtonStyle.Text.Filled.Primary,
                VidzyButtonStyle.Text.Filled.Secondary,
                VidzyButtonStyle.Text.Filled.Error,
                VidzyButtonStyle.Text.Filled.Success,
                VidzyButtonStyle.Text.Tonal,
            )
        val outlineButtonStyles =
            listOf(
                VidzyButtonStyle.Text.Outline.Primary,
                VidzyButtonStyle.Text.Outline.Secondary,
                VidzyButtonStyle.Text.Outline.Error,
                VidzyButtonStyle.Text.Outline.Success,
            )
        val textButtonStyles = listOf(VidzyButtonStyle.Text.Primary, VidzyButtonStyle.Text.White)
        val iconButtonStyles =
            listOf(
                VidzyButtonStyle.Icon.Primary,
                VidzyButtonStyle.Icon.Tonal,
                VidzyButtonStyle.Icon.Elevated,
                VidzyButtonStyle.Icon.NoBack,
            )
        val buttonSpecs =
            listOf(
                VidzyButtonSpec.Giant,
                VidzyButtonSpec.Large,
                VidzyButtonSpec.Medium,
                VidzyButtonSpec.Small,
                VidzyButtonSpec.Tiny,
            )
        val arrowIcon: @Composable (Boolean) -> Unit = { isRtl ->
            val color = LocalContentColor.current
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                val centerY = size.height / 2f
                val startX = if (isRtl) size.width * 0.68f else size.width * 0.32f
                val endX = if (isRtl) size.width * 0.32f else size.width * 0.68f
                val headX = endX
                val headBackX = if (isRtl) size.width * 0.48f else size.width * 0.52f

                drawLine(
                    color = color,
                    start = Offset(startX, centerY),
                    end = Offset(endX, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(headBackX, size.height * 0.34f),
                    end = Offset(headX, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(headBackX, size.height * 0.66f),
                    end = Offset(headX, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            listOf(filledButtonStyles, outlineButtonStyles, textButtonStyles).forEach { styles ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    styles.asReversed().forEach { style ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            buttonSpecs.asReversed().forEach { buttonSpec ->
                                VidzyButton(
                                    text = "پرداخت",
                                    onClick = {},
                                    style = style,
                                    buttonSpec = buttonSpec,
                                    enabled = true,
                                    leadingIcon = { arrowIcon(true) },
                                    trailingIcon = { arrowIcon(false) },
                                )
                            }
                        }
                    }
                }
            }

            listOf(
                VidzyButtonStyle.Text.Filled.Primary,
                VidzyButtonStyle.Text.Outline.Primary,
                VidzyButtonStyle.Text.Primary,
            )
                .forEach { style ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        buttonSpecs.asReversed().forEach { buttonSpec ->
                            VidzyButton(
                                text = "پرداخت",
                                onClick = {},
                                style = style,
                                buttonSpec = buttonSpec,
                                enabled = false,
                                leadingIcon = { arrowIcon(true) },
                                trailingIcon = { arrowIcon(false) },
                            )
                        }
                    }
                }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                iconButtonStyles.asReversed().forEach { style ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        buttonSpecs.asReversed().forEach { buttonSpec ->
                            VidzyIconButton(
                                onClick = {},
                                buttonSpec = buttonSpec,
                                style = style,
                                icon = { arrowIcon(true) },
                            )
                        }
                    }
                }
            }
        }
    }
}

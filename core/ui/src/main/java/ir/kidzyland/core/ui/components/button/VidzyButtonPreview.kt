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
import androidx.compose.ui.util.fastForEachReversed
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme

private val filledButtonStyles: List<VidzyButtonStyle.Text> =
    listOf(
        VidzyButtonStyle.Text.Filled.Primary,
        VidzyButtonStyle.Text.Filled.Secondary,
        VidzyButtonStyle.Text.Filled.Error,
        VidzyButtonStyle.Text.Filled.Success,
        VidzyButtonStyle.Text.Tonal,
    )

private val outlineButtonStyles: List<VidzyButtonStyle.Text> =
    listOf(
        VidzyButtonStyle.Text.Outline.Primary,
        VidzyButtonStyle.Text.Outline.Secondary,
        VidzyButtonStyle.Text.Outline.Error,
        VidzyButtonStyle.Text.Outline.Success,
    )

private val textButtonStyles: List<VidzyButtonStyle.Text> =
    listOf(
        VidzyButtonStyle.Text.Primary,
        VidzyButtonStyle.Text.White,
    )

private val iconButtonStyles: List<VidzyButtonStyle.Icon> =
    listOf(
        VidzyButtonStyle.Icon.Primary,
        VidzyButtonStyle.Icon.Tonal,
        VidzyButtonStyle.Icon.Elevated,
        VidzyButtonStyle.Icon.NoBack,
    )

private val buttonSpecs =
    listOf(
        VidzyButtonSpec.Giant,
        VidzyButtonSpec.Large,
        VidzyButtonSpec.Medium,
        VidzyButtonSpec.Small,
        VidzyButtonSpec.Tiny,
    )

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1200, widthDp = 1000)
@Composable
private fun VidzyButtonMatrixPreview() {
    ProvideVidzyTheme { ButtonMatrixPreview() }
}

@Composable
private fun ButtonMatrixPreview() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ButtonPreviewSection(styles = filledButtonStyles)
        ButtonPreviewSection(styles = outlineButtonStyles)
        ButtonPreviewSection(styles = textButtonStyles)
        ButtonPreviewRow(style = VidzyButtonStyle.Text.Filled.Primary, enabled = false)
        ButtonPreviewRow(style = VidzyButtonStyle.Text.Outline.Primary, enabled = false)
        ButtonPreviewRow(style = VidzyButtonStyle.Text.Primary, enabled = false)
        IconButtonPreviewSection()
    }
}

@Composable
private fun ButtonPreviewSection(styles: List<VidzyButtonStyle.Text>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        styles.fastForEachReversed { style -> ButtonPreviewRow(style = style, enabled = true) }
    }
}

@Composable
private fun ButtonPreviewRow(
    style: VidzyButtonStyle.Text,
    enabled: Boolean,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttonSpecs.fastForEachReversed { buttonSpec -> ButtonSizePreview(buttonSpec, style, enabled) }
    }
}

@Composable
private fun ButtonSizePreview(
    size: VidzyButtonSpec,
    style: VidzyButtonStyle.Text,
    enabled: Boolean,
) {
    VidzyButton(
        text = "پرداخت",
        onClick = {},
        style = style,
        buttonSpec = size,
        enabled = enabled,
        leadingIcon = { PreviewArrowIcon(isRtl = true) },
        trailingIcon = { PreviewArrowIcon(isRtl = false) },
    )
}

@Composable
private fun IconButtonPreviewSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        iconButtonStyles.fastForEachReversed { style -> IconButtonPreviewRow(style = style) }
    }
}

@Composable
private fun IconButtonPreviewRow(style: VidzyButtonStyle.Icon) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttonSpecs.fastForEachReversed { buttonSpec ->
            VidzyIconButton(
                onClick = {},
                buttonSpec = buttonSpec,
                style = style,
                icon = { PreviewArrowIcon(isRtl = true) },
            )
        }
    }
}

@Composable
private fun PreviewArrowIcon(isRtl: Boolean) {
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

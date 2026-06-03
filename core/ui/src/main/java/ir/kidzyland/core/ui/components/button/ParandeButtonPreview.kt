package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

private val filledButtonStyles: List<ParandeButtonStyle.Text> =
    listOf(
        ParandeButtonStyle.Filled.Primary,
        ParandeButtonStyle.Filled.Secondary,
        ParandeButtonStyle.Filled.Error,
        ParandeButtonStyle.Filled.Success,
    )

private val tonalButtonStyles: List<ParandeButtonStyle.Text> =
    listOf(ParandeButtonStyle.Tonal.Enabled, ParandeButtonStyle.Tonal.Active)

private val outlineButtonStyles: List<ParandeButtonStyle.Text> =
    listOf(
        ParandeButtonStyle.Outline.Primary,
        ParandeButtonStyle.Outline.Secondary,
        ParandeButtonStyle.Outline.Error,
        ParandeButtonStyle.Outline.Success,
    )

private val iconButtonStyles =
    listOf(
        ParandeButtonStyle.Icon.Primary,
        ParandeButtonStyle.Icon.Secondary,
        ParandeButtonStyle.Icon.Error,
        ParandeButtonStyle.Icon.Success,
    )

private val buttonSpecs =
    listOf(
        ParandeButtonSpec.Small,
        ParandeButtonSpec.Medium,
        ParandeButtonSpec.Large,
        ParandeButtonSpec.Giant,
    )

@Composable
private fun ButtonMatrixPreview() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        listOf(filledButtonStyles, tonalButtonStyles, outlineButtonStyles).forEach { styles ->
            ButtonPreviewSection(styles = styles)
        }

        IconButtonPreviewSection()
    }
}

@Composable
private fun ButtonPreviewSection(styles: List<ParandeButtonStyle.Text>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        styles.forEach { style -> ButtonPreviewRow(style = style, enabled = true) }

        ButtonPreviewRow(style = styles.first(), enabled = false)
    }
}

@Composable
private fun ButtonPreviewRow(style: ParandeButtonStyle.Text, enabled: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttonSpecs.forEach { buttonSpec -> ButtonSizePreview(buttonSpec, style, enabled) }
    }
}

@Composable
private fun ButtonSizePreview(
    size: ParandeButtonSpec,
    style: ParandeButtonStyle.Text,
    enabled: Boolean,
) {
    ParandeButton(
        text = "تایید",
        onClick = {},
        style = style,
        buttonSpec = size,
        enabled = enabled,
        leadingIcon = R.drawable.arrow,
        trailingIcon = R.drawable.arrow,
    )
}

@Composable
private fun IconButtonPreviewSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        iconButtonStyles.forEach { style -> IconButtonPreviewRow(style = style) }
    }
}

@Composable
private fun IconButtonPreviewRow(style: ParandeButtonStyle.Icon) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttonSpecs.forEach { buttonSpec ->
            ParandeIconButton(
                onClick = {},
                icon = R.drawable.arrow,
                buttonSpec = buttonSpec,
                style = style,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1200, widthDp = 700)
@Composable
private fun ParandeButtonMatrixPreview() {
    ProvideParandeTheme(darkTheme = false) { ButtonMatrixPreview() }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1200, widthDp = 700)
@Composable
private fun ParandeButtonMatrixDarkPreview() {
    ProvideParandeTheme(darkTheme = true) { ButtonMatrixPreview() }
}

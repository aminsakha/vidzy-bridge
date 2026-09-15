package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Preview(showBackground = true, widthDp = 1100, heightDp = 1900)
@Composable
private fun ParandeButtonFigmaMatrixPreview() {
    ProvideParandeTheme {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .background(ParandeTheme.colors.surfaceCard)
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ParandeButtonStyle.entries.forEach { style ->
                ButtonStyleSection(style = style)
            }
        }
    }
}

@Composable
private fun ButtonStyleSection(style: ParandeButtonStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewLabel(text = style.name)

        ParandeButtonColor.entries.forEach { color ->
            ButtonMatrixRow(label = color.name, style = style, color = color)
        }
        ButtonMatrixRow(
            label = "Disabled",
            style = style,
            color = ParandeButtonColor.Primary,
            enabled = false,
        )
        ButtonMatrixRow(
            label = "Loading",
            style = style,
            color = ParandeButtonColor.Primary,
            loading = true,
        )
    }
}

@Composable
private fun ButtonMatrixRow(
    label: String,
    style: ParandeButtonStyle,
    color: ParandeButtonColor,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreviewLabel(text = label, modifier = Modifier.width(76.dp))
        ParandeButtonSize.entries.forEach { size ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ParandeButton(
                    text = "تایید",
                    onClick = {},
                    style = style,
                    color = color,
                    size = size,
                    enabled = enabled,
                    loading = loading,
                    leadingIcon = R.drawable.arrow,
                    trailingIcon = R.drawable.arrow,
                )
                ParandeIconButton(
                    icon = R.drawable.arrow,
                    onClick = {},
                    style = style,
                    color = color,
                    size = size,
                    enabled = enabled,
                    loading = loading,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 720, heightDp = 440)
@Composable
private fun ParandeButtonContentPreview() {
    ProvideParandeTheme {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .background(ParandeTheme.colors.surfaceCard)
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeButtonStyle.entries.forEach { style ->
                PreviewLabel(text = style.name)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ParandeButton(text = "تایید", onClick = {}, style = style)
                    ParandeButton(
                        text = "تایید",
                        onClick = {},
                        style = style,
                        leadingIcon = R.drawable.arrow,
                    )
                    ParandeButton(
                        text = "تایید",
                        onClick = {},
                        style = style,
                        trailingIcon = R.drawable.arrow,
                    )
                    ParandeButton(
                        text = "تایید",
                        onClick = {},
                        style = style,
                        leadingIcon = R.drawable.arrow,
                        trailingIcon = R.drawable.arrow,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewLabel(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = ParandeTheme.typography.labelSmall.copy(color = ParandeTheme.colors.textOnSurface),
    )
}

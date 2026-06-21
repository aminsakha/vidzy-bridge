package ir.kidzyland.core.ui.components.button

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1200, widthDp = 700)
@Composable
private fun ParandeButtonMatrixPreview() {
    ProvideParandeTheme(darkTheme = false) {
        val buttonSpecs =
            listOf(
                ParandeButtonSpec.Small,
                ParandeButtonSpec.Medium,
                ParandeButtonSpec.Large,
                ParandeButtonSpec.Giant,
            )

        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            listOf(
                    listOf(
                        ParandeButtonStyle.Filled.Primary,
                        ParandeButtonStyle.Filled.Secondary,
                        ParandeButtonStyle.Filled.Error,
                        ParandeButtonStyle.Filled.Success,
                    ),
                    listOf(ParandeButtonStyle.Tonal.Enabled, ParandeButtonStyle.Tonal.Active),
                    listOf(
                        ParandeButtonStyle.Outline.Primary,
                        ParandeButtonStyle.Outline.Secondary,
                        ParandeButtonStyle.Outline.Error,
                        ParandeButtonStyle.Outline.Success,
                    ),
                )
                .forEach { styles ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (styles + styles.first()).forEachIndexed { index, style ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                buttonSpecs.forEach { buttonSpec ->
                                    ParandeButton(
                                        text = "تایید",
                                        onClick = {},
                                        style = style,
                                        buttonSpec = buttonSpec,
                                        enabled = index < styles.size,
                                        leadingIcon = R.drawable.arrow,
                                        trailingIcon = R.drawable.arrow,
                                    )
                                }
                            }
                        }
                    }
                }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                        ParandeButtonStyle.Icon.Primary,
                        ParandeButtonStyle.Icon.Secondary,
                        ParandeButtonStyle.Icon.Error,
                        ParandeButtonStyle.Icon.Success,
                    )
                    .forEach { style ->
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
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1200, widthDp = 700)
@Composable
private fun ParandeButtonMatrixDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        val buttonSpecs =
            listOf(
                ParandeButtonSpec.Small,
                ParandeButtonSpec.Medium,
                ParandeButtonSpec.Large,
                ParandeButtonSpec.Giant,
            )

        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            listOf(
                    listOf(
                        ParandeButtonStyle.Filled.Primary,
                        ParandeButtonStyle.Filled.Secondary,
                        ParandeButtonStyle.Filled.Error,
                        ParandeButtonStyle.Filled.Success,
                    ),
                    listOf(ParandeButtonStyle.Tonal.Enabled, ParandeButtonStyle.Tonal.Active),
                    listOf(
                        ParandeButtonStyle.Outline.Primary,
                        ParandeButtonStyle.Outline.Secondary,
                        ParandeButtonStyle.Outline.Error,
                        ParandeButtonStyle.Outline.Success,
                    ),
                )
                .forEach { styles ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (styles + styles.first()).forEachIndexed { index, style ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                buttonSpecs.forEach { buttonSpec ->
                                    ParandeButton(
                                        text = "تایید",
                                        onClick = {},
                                        style = style,
                                        buttonSpec = buttonSpec,
                                        enabled = index < styles.size,
                                        leadingIcon = R.drawable.arrow,
                                        trailingIcon = R.drawable.arrow,
                                    )
                                }
                            }
                        }
                    }
                }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                        ParandeButtonStyle.Icon.Primary,
                        ParandeButtonStyle.Icon.Secondary,
                        ParandeButtonStyle.Icon.Error,
                        ParandeButtonStyle.Icon.Success,
                    )
                    .forEach { style ->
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
            }
        }
    }
}

package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Preview(showBackground = true, backgroundColor = 0xFFA4A4A4, widthDp = 680, heightDp = 300)
@Composable
private fun ParandeOtherLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ParandeBadge(text = "تموم شده")
                ParandeBadge(text = "تموم شده", state = ParandeBadgeState.Error)
                ParandeBadge(text = "تموم شده", state = ParandeBadgeState.Success)
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ParandeCheckbox(checked = false)
                ParandeCheckbox(checked = true)
                ParandeCheckbox(checked = true, state = ParandeCheckboxState.Error)
                ParandeCheckbox(checked = true, state = ParandeCheckboxState.Success)
                ParandeCheckbox(checked = true, state = ParandeCheckboxState.Disabled)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1f, 0.7f, 0.5f, 0.2f, 0f).forEach { progress ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ParandeStar(progress = progress)
                        ParandeStar(progress = progress)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ParandeRate(selectedCount = 0)
                ParandeRate(selectedCount = 3)
                ParandeRate(selectedCount = 5)
                ParandeRate(count = 7, selectedCount = 2)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 680, heightDp = 300)
@Composable
private fun ParandeOtherDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ParandeBadge(text = "تموم شده")
                ParandeBadge(text = "تموم شده", state = ParandeBadgeState.Error)
                ParandeBadge(text = "تموم شده", state = ParandeBadgeState.Success)
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ParandeCheckbox(checked = false)
                ParandeCheckbox(checked = true)
                ParandeCheckbox(checked = true, state = ParandeCheckboxState.Error)
                ParandeCheckbox(checked = true, state = ParandeCheckboxState.Success)
                ParandeCheckbox(checked = true, state = ParandeCheckboxState.Disabled)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1f, 0.7f, 0.5f, 0.2f, 0f).forEach { progress ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ParandeStar(progress = progress)
                        ParandeStar(progress = progress)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ParandeRate(selectedCount = 0)
                ParandeRate(selectedCount = 3)
                ParandeRate(selectedCount = 5)
                ParandeRate(count = 7, selectedCount = 2)
            }
        }
    }
}

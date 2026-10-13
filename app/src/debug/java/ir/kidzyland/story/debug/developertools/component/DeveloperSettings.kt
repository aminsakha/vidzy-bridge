package ir.kidzyland.story.debug.developertools.component

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Action

@Composable
internal fun DeveloperSettings(state: DeveloperToolsContract.State, onAction: (Action) -> Unit, modifier: Modifier) {
    var infoExpanded by rememberSaveable { mutableStateOf(false) }
    var tokensExpanded by rememberSaveable { mutableStateOf(false) }
    var pendingEnvironment by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var importing by rememberSaveable { mutableStateOf(false) }
    val busy = state.isApplying || state.isChangingEnvironment
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.dev_environment), style = ParandeTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true, false).forEach { production ->
                FilterChip(selected = production == state.isProduction, enabled = !busy,
                    onClick = { if (production != state.isProduction) pendingEnvironment = production },
                    label = { Text(stringResource(if (production) R.string.dev_production else R.string.dev_sandbox)) })
            }
        }
        ParandeButton(stringResource(R.string.dev_api_logs), { onAction(Action.LogsClicked) }, Modifier.fillMaxWidth())
        DeveloperExpandableSection(stringResource(R.string.dev_info), infoExpanded, { infoExpanded = !infoExpanded }) {
            SelectionContainer { Text(state.info, style = ParandeTheme.typography.bodyLarge) }
        }
        DeveloperExpandableSection(stringResource(R.string.dev_tokens), tokensExpanded, { tokensExpanded = !tokensExpanded }) {
            listOf(
                Triple(R.string.dev_access_token, state.accessToken, { value: String -> onAction(Action.AccessTokenChanged(value)) }),
                Triple(R.string.dev_refresh_token, state.refreshToken, { value: String -> onAction(Action.RefreshTokenChanged(value)) }),
            ).forEach { (label, value, onChange) ->
                // Tokens need multiline editing; the DS input is intentionally single-line.
                OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), enabled = !busy,
                    label = { Text(stringResource(label)) }, minLines = 2, maxLines = 6)
            }
            ParandeButton(stringResource(R.string.dev_apply), { onAction(Action.ApplyClicked) },
                Modifier.fillMaxWidth(), loading = state.isApplying, enabled = !state.isChangingEnvironment)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    R.string.dev_copy to { onAction(Action.CopyClicked(state.refreshToken)) },
                    R.string.dev_paste to { onAction(Action.PasteClicked) },
                    R.string.dev_save to { onAction(Action.SaveClicked) },
                    R.string.dev_import to { importing = true },
                    R.string.dev_export to { onAction(Action.ExportClicked) },
                ).forEach { (label, click) ->
                    TextButton(onClick = click, enabled = !busy) { Text(stringResource(label)) }
                }
                listOf(R.string.dev_app, R.string.dev_pwa).forEach { label ->
                    TextButton(onClick = {}, enabled = false) { Text(stringResource(label)) }
                }
            }
            state.savedTokens.forEach { token ->
                HorizontalDivider()
                Text(token.name ?: stringResource(R.string.dev_unknown_user), style = ParandeTheme.typography.titleMedium)
                SelectionContainer { Text(token.token, style = ParandeTheme.typography.bodyLarge) }
                FlowRow {
                    TextButton(onClick = { onAction(Action.RefreshTokenChanged(token.token)) }, enabled = !busy) {
                        Text(stringResource(R.string.dev_use))
                    }
                    TextButton(onClick = { onAction(Action.RemoveClicked(token.token)) }) {
                        Text(stringResource(R.string.dev_remove), color = ParandeTheme.colors.error)
                    }
                }
            }
        }
    }
    pendingEnvironment?.let { production ->
        AlertDialog(
            onDismissRequest = { pendingEnvironment = null },
            title = { Text(stringResource(R.string.dev_environment)) },
            text = { Text(stringResource(R.string.dev_change_environment)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingEnvironment = null
                    onAction(Action.ChangeEnvironment(production))
                }) { Text(stringResource(R.string.dev_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingEnvironment = null }) { Text(stringResource(R.string.dev_cancel)) }
            },
        )
    }
    if (importing) {
        var tokens by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { importing = false },
            title = { Text(stringResource(R.string.dev_import)) },
            text = {
                OutlinedTextField(tokens, { tokens = it },
                    label = { Text(stringResource(R.string.dev_import_hint)) }, minLines = 3)
            },
            confirmButton = {
                TextButton(onClick = {
                    onAction(Action.ImportConfirmed(tokens))
                    importing = false
                }, enabled = tokens.isNotBlank()) { Text(stringResource(R.string.dev_import)) }
            },
            dismissButton = {
                TextButton(onClick = { importing = false }) { Text(stringResource(R.string.dev_cancel)) }
            },
        )
    }
}

@Composable
private fun DeveloperExpandableSection(
    title: String,
    expanded: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "sectionChevron")
    val description = stringResource(if (expanded) R.string.dev_expanded else R.string.dev_collapsed)
    val clickLabel = stringResource(if (expanded) R.string.dev_collapse else R.string.dev_expand)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ParandeTheme.colors.surface,
        contentColor = ParandeTheme.colors.textOnSurface,
        border = BorderStroke(1.dp, ParandeTheme.colors.borderDefault),
    ) {
        Column(Modifier.animateContentSize()) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    .semantics { stateDescription = description }
                    .clickable(role = Role.Button, onClickLabel = clickLabel, onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, Modifier.weight(1f), style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textBrand)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null,
                    modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = rotation },
                    tint = ParandeTheme.colors.textBrand)
            }
            if (expanded) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
            }
        }
    }
}

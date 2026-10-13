package ir.kidzyland.story.debug.developertools.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.textfield.ParandeTextField
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Action
import ir.kidzyland.story.debug.developertools.model.ApiLogUiModel

@Composable
internal fun ApiLogSearch(state: DeveloperToolsContract.State, onAction: (Action) -> Unit) {
    ParandeTextField(value = state.query, onValueChange = { onAction(Action.QueryChanged(it)) },
        label = stringResource(R.string.dev_search), modifier = Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DeveloperToolsContract.SearchType.entries.forEach { type ->
            FilterChip(selected = state.searchType == type,
                onClick = { onAction(Action.SearchTypeSelected(type)) },
                label = { Text(stringResource(type.label)) })
        }
    }
    ParandeButton(text = stringResource(R.string.dev_clear_logs),
        color = ParandeButtonColor.Error, size = ParandeButtonSize.Small,
        onClick = { onAction(Action.ClearClicked) })
}

@Composable
internal fun ApiLogList(logs: List<ApiLogUiModel>, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    if (logs.isEmpty()) {
        Text(stringResource(R.string.dev_no_logs), modifier.padding(16.dp),
            style = ParandeTheme.typography.bodyLarge)
        return
    }
    LazyColumn(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(logs, key = { it.id }) { log ->
            Surface(onClick = { onAction(Action.LogClicked(log.id)) },
                shape = RoundedCornerShape(12.dp),
                color = ParandeTheme.colors.surface,
                contentColor = ParandeTheme.colors.textOnSurface,
                border = BorderStroke(1.dp, ParandeTheme.colors.borderDefault)) {
                Column(Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(log.method, style = ParandeTheme.typography.titleMedium)
                        log.statusCode?.let { code ->
                            Text(code.toString(), color = if (code in 200..299) {
                                ParandeTheme.colors.success
                            } else ParandeTheme.colors.error)
                        }
                        Text(log.time, style = ParandeTheme.typography.overlineMedium)
                    }
                    Text(log.url, style = ParandeTheme.typography.bodyLarge)
                    log.duration?.let { Text("${it}ms", style = ParandeTheme.typography.overlineMedium) }
                }
            }
        }
    }
}

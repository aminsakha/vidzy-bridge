package ir.kidzyland.story.debug.developertools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.textfield.ParandeTextField
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Action
import ir.kidzyland.story.debug.developertools.component.ApiLogDetails
import ir.kidzyland.story.debug.developertools.component.ApiLogList
import ir.kidzyland.story.debug.developertools.component.ApiLogSearch
import ir.kidzyland.story.debug.developertools.component.DeveloperSettings

@Composable
internal fun DeveloperToolsScreenRoot(route: NavKey, viewModel: DeveloperToolsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(route) {
        if (route is LogDetailsRoute) viewModel.onAction(Action.DetailsOpened(route.id))
    }
    DeveloperToolsScreen(route, state, viewModel::onAction)
}

@Composable
private fun DeveloperToolsScreen(route: NavKey, state: DeveloperToolsContract.State, onAction: (Action) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ParandeTopBar(
            title = stringResource(when (route) {
                SettingsRoute -> R.string.dev_tools_title
                LogsRoute -> R.string.dev_api_logs
                else -> R.string.dev_api_details
            }),
            actionOneIcon = R.drawable.ic_login_back,
            onActionOneClick = { onAction(Action.BackClicked) },
        )
        when (route) {
            SettingsRoute -> DeveloperSettings(state, onAction, Modifier.weight(1f))
            LogsRoute -> {
                ApiLogSearch(state, onAction)
                ApiLogList(state.logs, onAction, Modifier.weight(1f))
            }
            is LogDetailsRoute -> {
                ParandeTextField(value = state.highlight,
                    onValueChange = { onAction(Action.HighlightChanged(it)) },
                    label = stringResource(R.string.dev_highlight), modifier = Modifier.fillMaxWidth())
                val log = state.selectedLog?.takeIf { it.id == route.id }
                if (log == null) Text(stringResource(R.string.dev_no_logs))
                else {
                    ParandeButton(text = stringResource(R.string.dev_copy), onClick = {
                        onAction(Action.CopyClicked(log.url + "\n" + log.requestBody))
                    })
                    ApiLogDetails(log, state.highlight, onAction, Modifier.weight(1f))
                }
            }
        }
    }
}

@Preview(name = "ابزارهای توسعه", locale = "fa", widthDp = 400, heightDp = 800, showBackground = true)
@Composable
private fun DeveloperToolsPreview() {
    ProvideParandeTheme { DeveloperToolsScreen(SettingsRoute, DeveloperToolsContract.State(), {}) }
}

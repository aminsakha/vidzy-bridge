package ir.kidzyland.story.debug.developertools.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Action
import ir.kidzyland.story.debug.developertools.model.ApiLogUiModel
import ir.kidzyland.story.debug.developertools.model.prettyPrintJson

@Composable
internal fun ApiLogDetails(
    log: ApiLogUiModel,
    highlight: String,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.dev_request), style = ParandeTheme.typography.titleLarge)
        log.statusCode?.let { ApiLogValue(R.string.dev_status, it.toString(), highlight, onAction) }
        ApiLogValue(R.string.dev_time, log.time, highlight, onAction)
        log.duration?.let { ApiLogValue(R.string.dev_duration, it.toString(), highlight, onAction) }
        ApiLogValue(R.string.dev_method, log.method, highlight, onAction)
        ApiLogValue(R.string.dev_url, log.url, highlight, onAction)
        ApiLogValue(R.string.dev_request_body, log.requestBody, highlight, onAction, pretty = true)
        ApiLogValue(R.string.dev_request_headers, log.requestHeaders, highlight, onAction)
        Text(stringResource(R.string.dev_response), style = ParandeTheme.typography.titleLarge)
        ApiLogValue(R.string.dev_response_body, log.responseBody, highlight, onAction, pretty = true)
        if (log.statusCode !in 200..299) {
            ApiLogValue(R.string.dev_error, log.responseBody, highlight, onAction)
        }
        ApiLogValue(R.string.dev_response_headers, log.responseHeaders, highlight, onAction)
    }
}

@Composable
private fun ApiLogValue(
    label: Int,
    value: String,
    highlight: String,
    onAction: (Action) -> Unit,
    pretty: Boolean = false,
) {
    val text = remember(value, pretty) { if (pretty) value.prettyPrintJson() else value }
    val color = ParandeTheme.colors.yellow
    val highlighted = remember(text, highlight, color) { text.highlight(highlight, color) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(label), style = ParandeTheme.typography.titleSmall,
            color = ParandeTheme.colors.textBrand)
        SelectionContainer {
            Text(highlighted, style = ParandeTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth().clickable { onAction(Action.CopyClicked(value)) }
                    .padding(vertical = 4.dp))
        }
    }
}

private fun String.highlight(query: String, color: Color): AnnotatedString {
    val index = if (query.isEmpty()) -1 else indexOf(query, ignoreCase = true)
    if (index < 0) return AnnotatedString(this)
    return buildAnnotatedString {
        append(this@highlight.substring(0, index))
        withStyle(SpanStyle(background = color)) {
            append(this@highlight.substring(index, index + query.length))
        }
        append(this@highlight.substring(index + query.length))
    }
}

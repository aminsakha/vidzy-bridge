package ir.vidzy.app.view.activity.api_log.ui.apiLogDetails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.app.view.activity.api_log.ui.component.DeveloperSettingDivider
import ir.vidzy.app.view.activity.api_log.ui.component.DeveloperSettingTitle
import ir.vidzy.app.view.activity.api_log.util.copyToClipboard
import ir.vidzy.app.view.activity.api_log.util.highlight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiLogDetailsScreen(
    onBackClick: () -> Unit,
    viewModel: ApiLogDetailsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("API Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            state.log?.let { log ->
                                context.copyToClipboard(
                                    "API Log",
                                    log.url + "\n" + (log.body ?: ""),
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Copy")
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color.White)) {
            OutlinedTextField(
                value = state.searchText,
                onValueChange = { viewModel.onSearchTextChanged(it) },
                placeholder = { Text("Highlight text...") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                textStyle = TextStyle(textDirection = TextDirection.Ltr),
                singleLine = true,
            )

            state.log?.let { log ->
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp)
                ) {
                    DeveloperSettingTitle(text = "Request")
                    ApiDetailsItem("Status Code") {
                        Text(
                            text = log.response.statusCode.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier =
                                Modifier.clip(CircleShape)
                                    .background(
                                        getStatusCodeBackgroundColor(log.response.statusCode)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    ApiDetailsItem("Time") { Text(log.timeString) }
                    ApiDetailsItem("Duration") {
                        Text(
                            text = "${log.response.duration}ms",
                            color = getDurationColor(log.response.duration),
                        )
                    }
                    ApiDetailsItem("Method") { Text(log.method) }
                    ApiDetailsItem("Url") {
                        Text(
                            text = log.url.highlight(state.searchText, Color.Yellow),
                            modifier =
                                Modifier.clickable { context.copyToClipboard("URL", log.url) },
                        )
                    }
                    ApiDetailsItem("Request Body") {
                        Text(
                            text =
                                state.prettyRequestBody.highlight(state.searchText, Color.Yellow),
                            modifier =
                                Modifier.clickable {
                                    context.copyToClipboard("Body", log.body ?: "")
                                },
                        )
                    }
                    ApiDetailsItem("Request Headers") {
                        Text(
                            text = log.headerString.highlight(state.searchText, Color.Yellow),
                            modifier =
                                Modifier.clickable {
                                    context.copyToClipboard("Headers", log.headerString)
                                },
                        )
                    }

                    DeveloperSettingDivider()

                    DeveloperSettingTitle(text = "Response")
                    ApiDetailsItem("Response Body") {
                        Text(
                            text =
                                state.prettyResponseBody.highlight(state.searchText, Color.Yellow),
                            modifier =
                                Modifier.clickable {
                                    context.copyToClipboard("Body", log.response.body ?: "")
                                },
                        )
                    }
                    ApiDetailsItem("Error") {
                        Text(
                            text = log.response.error ?: "-- No error --",
                            color = if (log.response.error != null) Color.Red else Color.Gray,
                        )
                    }
                    ApiDetailsItem("Response Headers") {
                        Text(
                            text =
                                log.response.headerString.highlight(state.searchText, Color.Yellow),
                            modifier =
                                Modifier.clickable {
                                    context.copyToClipboard("Headers", log.response.headerString)
                                },
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun ApiDetailsItem(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        content()
    }
}

private fun getStatusCodeBackgroundColor(statusCode: Int): Color {
    return if (statusCode in 200..299) Color(0xFF4CAF50) else Color(0xFFF44336)
}

private fun getDurationColor(duration: Long): Color {
    return when {
        duration < 300 -> Color(0xFF4CAF50)
        duration < 1000 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }
}

package ir.vidzy.app.view.activity.api_log.ui.apiLogList

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.app.R
import ir.vidzy.app.view.activity.api_log.ui.component.ApiLogRow
import ir.vidzy.app.view.activity.api_log.ui.component.DeveloperSettingDivider
import ir.vidzy.app.view.activity.api_log.ui.component.SearchTypeSheet
import ir.vidzy.app.view.activity.api_log.ui.model.ApiLogRowModel
import ir.vidzy.app.view.activity.api_log.ui.model.ApiSearchType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiLogListScreen(
    onBackClick: () -> Unit,
    onLogClick: (ApiLogRowModel) -> Unit,
    viewModel: ApiLogListViewModel = hiltViewModel(),
) {
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchType by viewModel.searchType.collectAsStateWithLifecycle()

    var showSearchTypeSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.background(colorResource(R.color.primary_color_blue_500)),
        topBar = {
            TopAppBar(
                title = { Text("API Logs") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.clearLogs() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear Logs")
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            SearchHeader(
                query = searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                searchType = searchType,
                onSearchTypeClick = { showSearchTypeSheet = true },
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(logs, key = { it.id }) { log ->
                    ApiLogRow(data = log, modifier = Modifier.clickable { onLogClick(log) })
                    DeveloperSettingDivider()
                }
            }
        }
        if (showSearchTypeSheet) {
            SearchTypeSheet(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                onSelect = {
                    viewModel.onSearchTypeChange(it)
                    showSearchTypeSheet = false
                },
            )
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    searchType: ApiSearchType,
    onSearchTypeClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Search...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
        )

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            onClick = onSearchTypeClick,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ) {
            Text(
                text = searchType.name,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

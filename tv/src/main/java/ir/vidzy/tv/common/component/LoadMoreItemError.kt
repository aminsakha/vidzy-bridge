package ir.vidzy.tv.common.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LoadMoreItemError(onRefresh: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onRefresh() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.error_server_timeout),
            style = VidzyTheme.typography.bodyMedium,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Center,
        )

        Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = null,
            tint = VidzyTheme.colors.onPrimary,
        )
    }
}

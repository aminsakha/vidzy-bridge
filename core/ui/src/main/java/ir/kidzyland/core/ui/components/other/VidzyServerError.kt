package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class EmptyStateType {
    INTERNET, SERVER
}

@Composable
fun VidzyEmptyState(
    modifier: Modifier = Modifier,
    type: EmptyStateType = EmptyStateType.SERVER,
    onRetryClick: () -> Unit
) {
    Column(
        modifier = modifier
            .padding(horizontal = 57.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(emptyStateImage(type)),
            contentDescription = null,
            modifier = Modifier.size(170.dp)
        )

        Text(
            text = emptyStateTitle(type),
            style = VidzyTheme.typography.titleLarge,
            color = VidzyTheme.colors.brandSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 32.dp)
        )

        Text(
            text = emptyStateDescription(type),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )

        VidzyButton(
            text = stringResource(R.string.retry_text),
            onClick = onRetryClick,
            style = VidzyButtonStyle.Text.Tonal,
            buttonSpec = VidzyButtonSpec.Medium,
            modifier = Modifier
                .padding(top = 40.dp)
                .fillMaxWidth(),
            trailingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_retry),
                    contentDescription = null
                )
            }
        )
    }
}

@Composable
private fun emptyStateImage(type: EmptyStateType): Int =
    when (type) {
        EmptyStateType.INTERNET -> R.drawable.ic_no_internet
        EmptyStateType.SERVER -> R.drawable.bg_problem_purple
    }

@Composable
private fun emptyStateTitle(type: EmptyStateType): String =
    when (type) {
        EmptyStateType.INTERNET -> stringResource(R.string.empty_state_no_network_title)
        EmptyStateType.SERVER -> stringResource(R.string.empty_state_server_error_title)
    }

@Composable
private fun emptyStateDescription(type: EmptyStateType): String =
    when (type) {
        EmptyStateType.INTERNET -> stringResource(R.string.empty_state_no_network_desc)
        EmptyStateType.SERVER -> stringResource(R.string.empty_state_server_error_desc)
    }

@Preview(device = "id:pixel_9")
@Composable
private fun VidzyEmptyStatePreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VidzyTheme.colors.brandPrimary)
        ) {
            VidzyEmptyState(type = EmptyStateType.INTERNET) { }

            Spacer(modifier = Modifier.height(14.dp))

            VidzyEmptyState(type = EmptyStateType.SERVER) { }
        }
    }
}
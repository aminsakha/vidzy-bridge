package ir.vidzy.app.feature.challenge.list.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
fun ChallengeErrorList(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.bg_problem_purple),
            contentDescription = null,
            modifier = Modifier.size(140.dp),
        )

        Text(
            text = stringResource(R.string.server_error_layout_description),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )

        VidzyButton(
            text = stringResource(R.string.Button_retry_text),
            onClick = onRetryClick,
            style = VidzyButtonStyle.Text.Tonal,
            buttonSpec = VidzyButtonSpec.Medium,
            modifier = Modifier.padding(top = 24.dp),
        )
    }
}

@Preview(name = "Challenge List Error")
@Composable
private fun ChallengeErrorListPreview() {
    ProvideVidzyTheme {
        ChallengeErrorList(onRetryClick = {})
    }
}

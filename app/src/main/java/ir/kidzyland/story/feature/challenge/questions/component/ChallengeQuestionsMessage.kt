package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun ChallengeQuestionsMessage(message: String, onBackClick: () -> Unit, onRetryClick: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        Text(message, style = ParandeTheme.typography.bodyLarge, color = ParandeTheme.colors.textOnSurface, textAlign = TextAlign.Center)
        onRetryClick?.let { retry ->
            ParandeButton(text = stringResource(ir.kidzyland.core.ui.R.string.full_screen_error_retry), onClick = retry)
        }
        ParandeButton(text = stringResource(R.string.challenge_questions_back), onClick = onBackClick, color = ParandeButtonColor.Secondary)
    }
}

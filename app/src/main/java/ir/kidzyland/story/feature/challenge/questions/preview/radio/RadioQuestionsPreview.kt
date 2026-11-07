package ir.kidzyland.story.feature.challenge.questions.preview.radio

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsScreen
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario

@Preview(name = "تک‌انتخابی", group = "RADIO", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun RadioQuestionsPreview(
    @PreviewParameter(RadioPreviewProvider::class) scenario: ChallengeQuestionsPreviewScenario
) {
    ProvideParandeTheme { ChallengeQuestionsScreen(scenario.state, {}) }
}

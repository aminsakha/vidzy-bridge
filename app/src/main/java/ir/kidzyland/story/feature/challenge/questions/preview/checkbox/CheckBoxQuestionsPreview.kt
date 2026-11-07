package ir.kidzyland.story.feature.challenge.questions.preview.checkbox

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsScreen
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario

@Preview(name = "چندانتخابی", group = "CHECK_BOX", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun CheckBoxQuestionsPreview(
    @PreviewParameter(CheckBoxPreviewProvider::class) scenario: ChallengeQuestionsPreviewScenario
) {
    ProvideParandeTheme { ChallengeQuestionsScreen(scenario.state, {}) }
}

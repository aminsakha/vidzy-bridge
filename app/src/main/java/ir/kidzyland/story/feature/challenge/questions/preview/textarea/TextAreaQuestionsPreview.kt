package ir.kidzyland.story.feature.challenge.questions.preview.textarea

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsScreen
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario

@Preview(name = "پاسخ بلند", group = "TEXT_AREA", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun TextAreaQuestionsPreview(
    @PreviewParameter(TextAreaPreviewProvider::class) scenario: ChallengeQuestionsPreviewScenario,
) {
    ProvideParandeTheme {
        ChallengeQuestionsScreen(scenario.state, {})
    }
}

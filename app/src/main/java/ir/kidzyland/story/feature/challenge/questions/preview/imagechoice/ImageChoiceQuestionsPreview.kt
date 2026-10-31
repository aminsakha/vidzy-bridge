package ir.kidzyland.story.feature.challenge.questions.preview.imagechoice

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsScreen
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario

@Preview(
    name = "انتخاب تصویری",
    group = "IMAGE_CHOICE",
    locale = "fa",
    widthDp = 360,
    heightDp = 760,
)
@Composable
private fun ImageChoiceQuestionsPreview(
    @PreviewParameter(ImageChoicePreviewProvider::class) scenario: ChallengeQuestionsPreviewScenario
) {
    ProvideParandeTheme { ChallengeQuestionsScreen(scenario.state, {}) }
}

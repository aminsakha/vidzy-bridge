package ir.kidzyland.story.feature.challenge.questions.preview.textbox

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.textQuestionScenarios

internal class TextBoxPreviewProvider : PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    override val values = textQuestionScenarios(
        question = ChallengeQuestionUiModel(1, "پرنده چطور به دوستش کمک کرد؟", QuestionType.TEXT_BOX, validator = ChallengeQuestionValidator(maxLength = 45)),
        answer = "پرنده به حرف دوستش گوش کرد.",
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}

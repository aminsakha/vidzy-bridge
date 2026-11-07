package ir.kidzyland.story.feature.challenge.questions.preview.checkbox

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.choiceQuestionScenarios

internal class CheckBoxPreviewProvider :
    PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    override val values = choiceQuestionScenarios(QuestionType.CHECK_BOX)

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}

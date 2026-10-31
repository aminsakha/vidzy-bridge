package ir.kidzyland.story.feature.challenge.questions.preview.textarea

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.textQuestionScenarios

internal class TextAreaPreviewProvider : PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    override val values = textQuestionScenarios(
        question = ChallengeQuestionUiModel(1, "اگه جای شخصیت قصه بودی، چیکار می‌کردی؟", QuestionType.TEXT_AREA, validator = ChallengeQuestionValidator(maxLength = 500)),
        answer = "اول به حرف دوستم گوش می‌کردم.\nبعد با هم یه راه‌حل پیدا می‌کردیم.",
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}

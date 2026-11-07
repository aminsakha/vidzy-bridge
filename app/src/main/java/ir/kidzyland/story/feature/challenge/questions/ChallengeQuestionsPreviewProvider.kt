package ir.kidzyland.story.feature.challenge.questions

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel

internal data class ChallengeQuestionsPreviewScenario(val name: String, val state: ChallengeQuestionsContract.State)

internal class ChallengeQuestionsPreviewProvider : PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    private val questions = listOf(
        ChallengeQuestionUiModel(1, "او کیست و چه کرد؟", QuestionType.TEXT_BOX, validator = ChallengeQuestionValidator(maxLength = 50)),
        ChallengeQuestionUiModel(2, "اگه جای شخصیت قصه بودی، چیکار می‌کردی؟", QuestionType.TEXT_AREA, validator = ChallengeQuestionValidator(maxLength = 500)),
        ChallengeQuestionUiModel(3, "کدوم بخش قصه رو بیشتر دوست داشتی؟", QuestionType.TEXT_BOX, validator = ChallengeQuestionValidator(maxLength = 45)),
    )
    private val content = ChallengeQuestionsContract.State(
        title = "مسابقه قصه‌گویی",
        questions = questions,
        isQuestionsLoading = false,
    )

    override val values = sequenceOf(
        ChallengeQuestionsPreviewScenario("پاسخ کوتاه ـ خالی", content),
        ChallengeQuestionsPreviewScenario("پاسخ کوتاه ـ نوشته‌شده", content.copy(answers = mapOf(1L to AnswerDraft.Text("پرنده به دوستش کمک کرد.")))),
        ChallengeQuestionsPreviewScenario("پاسخ بلند ـ خالی", content.copy(currentQuestionIndex = 1)),
        ChallengeQuestionsPreviewScenario("پاسخ بلند ـ نوشته‌شده", content.copy(
            currentQuestionIndex = 1,
            answers = mapOf(2L to AnswerDraft.Text("اول به حرف دوستم گوش می‌کردم.\nبعد با هم یه راه‌حل پیدا می‌کردیم.")),
        )),
        ChallengeQuestionsPreviewScenario("پاسخ نامعتبر", content.copy(
            answers = mapOf(1L to AnswerDraft.Text("۱۲۳")),
            validationError = UiText.StringResource(R.string.challenge_questions_invalid),
        )),
        ChallengeQuestionsPreviewScenario("آخرین سوال ـ بدون ارسال", content.copy(currentQuestionIndex = 2)),
        ChallengeQuestionsPreviewScenario("یک سوال", content.copy(questions = questions.take(1))),
        ChallengeQuestionsPreviewScenario("بارگذاری", ChallengeQuestionsContract.State(isQuestionsLoading = true)),
        ChallengeQuestionsPreviewScenario("خطا و تلاش دوباره", content.copy(errorMessage = UiText.StringResource(R.string.error_no_network))),
        ChallengeQuestionsPreviewScenario("بدون سوال", content.copy(questions = emptyList())),
        ChallengeQuestionsPreviewScenario("نوع سوال پشتیبانی‌نشده", content.copy(unavailableMessage = UiText.StringResource(R.string.challenge_questions_unavailable))),
        ChallengeQuestionsPreviewScenario("تأیید خروج", content.copy(showExitConfirmation = true, answers = mapOf(1L to AnswerDraft.Text("پرنده")))),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}

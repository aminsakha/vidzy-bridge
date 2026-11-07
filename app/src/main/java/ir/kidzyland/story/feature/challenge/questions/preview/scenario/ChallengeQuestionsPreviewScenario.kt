package ir.kidzyland.story.feature.challenge.questions.preview.scenario

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel

internal data class ChallengeQuestionsPreviewScenario(
    val name: String,
    val state: ChallengeQuestionsContract.State,
    val toastMessage: UiText? = null,
    val toastType: ParandeTopToastType = ParandeTopToastType.Error,
)

internal fun textQuestionScenarios(question: ChallengeQuestionUiModel, answer: String): Sequence<ChallengeQuestionsPreviewScenario> {
    val questions = (1L..3L).map { question.copy(id = it) }
    val content = ChallengeQuestionsContract.State(
        title = "مسابقه قصه‌گویی",
        questions = questions,
        isQuestionsLoading = false,
    )
    val filled = content.copy(answers = mapOf(1L to AnswerDraft.Text(answer)))
    return sequenceOf(
        ChallengeQuestionsPreviewScenario("اولین سوال ـ خالی", content),
        ChallengeQuestionsPreviewScenario("اولین سوال ـ نوشته‌شده", filled),
        ChallengeQuestionsPreviewScenario("سوال میانی ـ پاسخ‌های حفظ‌شده", filled.copy(
            currentQuestionIndex = 1,
            answers = filled.answers + (2L to AnswerDraft.Text(answer)),
        )),
        ChallengeQuestionsPreviewScenario("آخرین سوال ـ ارسال پاسخ‌ها", filled.copy(
            currentQuestionIndex = 2,
            answers = questions.associate { it.id to AnswerDraft.Text(answer) },
        )),
        ChallengeQuestionsPreviewScenario("یک سوال ـ خالی", content.copy(questions = questions.take(1))),
        ChallengeQuestionsPreviewScenario("یک سوال ـ نوشته‌شده", filled.copy(questions = questions.take(1))),
        ChallengeQuestionsPreviewScenario("پاسخ الزامی", content.copy(
            answers = mapOf(1L to AnswerDraft.Text("")),
            validationError = UiText.StringResource(R.string.challenge_questions_required),
        )),
        ChallengeQuestionsPreviewScenario("کمتر از حداقل مجاز", content.copy(
            questions = questions.map { it.copy(validator = ChallengeQuestionValidator(minLength = 5, maxLength = question.maxLength)) },
            answers = mapOf(1L to AnswerDraft.Text("من")),
            validationError = UiText.StringResource(R.string.challenge_questions_min_length, 5),
        )),
        ChallengeQuestionsPreviewScenario("قالب پاسخ نامعتبر", content.copy(
            questions = questions.map { it.copy(validator = ChallengeQuestionValidator(regex = "[آ-ی ]+", maxLength = question.maxLength)) },
            answers = mapOf(1L to AnswerDraft.Text("۱۲۳")),
            validationError = UiText.StringResource(R.string.challenge_questions_invalid),
        )),
        ChallengeQuestionsPreviewScenario("حداکثر طول پاسخ", content.copy(
            answers = mapOf(1L to AnswerDraft.Text("$answer ".repeat(question.maxLength / (answer.length + 1) + 1).take(question.maxLength))),
        )),
        ChallengeQuestionsPreviewScenario("محدودیت طول از سرور", filled.copy(
            questions = questions.map { it.copy(validator = ChallengeQuestionValidator(maxLength = 50)) },
            answers = mapOf(1L to AnswerDraft.Text(answer.take(50))),
        )),
        ChallengeQuestionsPreviewScenario("بارگذاری", ChallengeQuestionsContract.State(isQuestionsLoading = true)),
        ChallengeQuestionsPreviewScenario("خطا و تلاش دوباره", ChallengeQuestionsContract.State(
            isQuestionsLoading = false,
            errorMessage = UiText.StringResource(R.string.error_no_network),
        )),
        ChallengeQuestionsPreviewScenario("بدون سوال", content.copy(questions = emptyList())),
        ChallengeQuestionsPreviewScenario("سوال‌ها در دسترس نیستند", content.copy(
            questions = emptyList(),
            unavailableMessage = UiText.StringResource(R.string.challenge_questions_unavailable),
        )),
        ChallengeQuestionsPreviewScenario("تأیید خروج", filled.copy(showExitConfirmation = true)),
    )
}

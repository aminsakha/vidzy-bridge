package ir.kidzyland.story.feature.challenge.questions.preview.file

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.model.formatFileSizeMegabytes
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario

internal class FilePreviewProvider : PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    private val question = ChallengeQuestionUiModel(
        id = 8,
        title = "نقاشی قشنگی که کشیدی رو برامون بفرست.",
        type = QuestionType.FILE,
        fileType = "IMAGE",
        maxFileSizeBytes = 15L * 1024 * 1024,
    )
    private val initial = ChallengeQuestionsContract.State(title = "مسابقه قصه‌گویی", questions = listOf(question))
    private val file = AnswerDraft.File(uri = "content://preview/file", name = "نام فایل")
    private val uploaded = initial.copy(answers = mapOf(8L to file.copy(hash = "uploaded-hash", status = AnswerDraft.UploadStatus.Success)))
    private val error = file.copy(status = AnswerDraft.UploadStatus.Error)

    override val values = sequenceOf(
        ChallengeQuestionsPreviewScenario("۱ ـ انتخاب فایل", initial),
        ChallengeQuestionsPreviewScenario("۲ ـ بارگذاری ۲۰ درصد", initial.copy(answers = mapOf(8L to file.copy(status = AnswerDraft.UploadStatus.Loading, progress = 20)))),
        ChallengeQuestionsPreviewScenario("۳ ـ فایل بارگذاری‌شده", uploaded),
        ChallengeQuestionsPreviewScenario("۴ ـ خطای فرمت", initial.copy(answers = mapOf(8L to error.copy(error = UiText.StringResource(R.string.challenge_file_wrong_type))))),
        ChallengeQuestionsPreviewScenario("۵ ـ خطای حجم", initial.copy(answers = mapOf(8L to error.copy(error = UiText.StringResource(R.string.challenge_file_too_large, formatFileSizeMegabytes(question.maxFileSizeBytes)))))),
        ChallengeQuestionsPreviewScenario("۶ ـ خطای بارگذاری و پیام خطا", initial.copy(answers = mapOf(8L to error)), toastMessage = UiText.StringResource(R.string.challenge_file_network_error)),
        ChallengeQuestionsPreviewScenario("۷ ـ تأیید ارسال فایل", uploaded.copy(showSubmitConfirmation = true)),
        ChallengeQuestionsPreviewScenario("۸ ـ پیام موفقیت ارسال", uploaded, toastMessage = UiText.StringResource(R.string.challenge_file_submitted), toastType = ParandeTopToastType.Success),
        ChallengeQuestionsPreviewScenario("بارگذاری بدون درصد", initial.copy(answers = mapOf(8L to file.copy(status = AnswerDraft.UploadStatus.Loading)))),
        ChallengeQuestionsPreviewScenario("لغو بارگذاری", initial.copy(answers = mapOf(8L to file.copy(status = AnswerDraft.UploadStatus.Cancelled)))),
        ChallengeQuestionsPreviewScenario("فایل ناخوانا", initial.copy(answers = mapOf(8L to error.copy(error = UiText.StringResource(R.string.challenge_file_unreadable))))),
        ChallengeQuestionsPreviewScenario("در حال ارسال پاسخ", uploaded.copy(isSubmitting = true)),
        ChallengeQuestionsPreviewScenario("خطای ارسال ـ فایل حفظ‌شده", uploaded.copy(submissionError = UiText.StringResource(R.string.error_no_network)), toastMessage = UiText.StringResource(R.string.error_no_network)),
        ChallengeQuestionsPreviewScenario("تأیید خروج", uploaded.copy(showExitConfirmation = true)),
        ChallengeQuestionsPreviewScenario("سوال فایل در میان سوال‌ها", initial.copy(questions = listOf(question.copy(id = 7), question, question.copy(id = 9)), currentQuestionIndex = 1)),
        ChallengeQuestionsPreviewScenario("سند", initial.copy(questions = listOf(question.copy(fileType = "DOCUMENT", title = "یه پایان تازه برای قصه بنویس و فایلش رو برامون بفرست.")))),
        ChallengeQuestionsPreviewScenario("صدا ـ ضبط غیرفعال", initial.copy(questions = listOf(question.copy(fileType = "MEDIA", title = "قصه رو با صدای خودت برامون بفرست.")))),
        ChallengeQuestionsPreviewScenario("همه فایل‌ها", initial.copy(questions = listOf(question.copy(fileType = "ALL")))),
    )

    override fun getDisplayName(index: Int) = values.elementAt(index).name
}

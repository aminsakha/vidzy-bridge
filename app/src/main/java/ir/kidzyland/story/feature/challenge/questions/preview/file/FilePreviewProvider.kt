package ir.kidzyland.story.feature.challenge.questions.preview.file

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.AudioRecording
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

    private val audioInitial = initial.copy(questions = listOf(question.copy(fileType = "MEDIA", title = "قصه‌ای که شنیدی رو با صدای قشنگ خودت برامون بفرست.")))
    private val audioTake = AudioRecording(phase = AudioRecording.Phase.Review, uri = "file:///preview/voice.m4a", durationMs = 147000, amplitudes = List(48) { ((it * 17 % 31) + 2) / 33f })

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
        ChallengeQuestionsPreviewScenario("صدا ـ انتخاب روش", audioInitial),
        ChallengeQuestionsPreviewScenario("صدا ـ آماده ضبط", audioInitial.copy(recordings = mapOf(8L to AudioRecording()))),
        ChallengeQuestionsPreviewScenario("صدا ـ در حال ضبط", audioInitial.copy(recordings = mapOf(8L to audioTake.copy(phase = AudioRecording.Phase.Recording, uri = null)))),
        ChallengeQuestionsPreviewScenario("صدا ـ آماده پخش", audioInitial.copy(recordings = mapOf(8L to audioTake))),
        ChallengeQuestionsPreviewScenario("صدا ـ در حال پخش", audioInitial.copy(recordings = mapOf(8L to audioTake.copy(isPlaying = true, positionMs = 67000)))),
        ChallengeQuestionsPreviewScenario("صدا ـ آماده‌سازی", audioInitial.copy(recordings = mapOf(8L to AudioRecording(isBusy = true)))),
        ChallengeQuestionsPreviewScenario("صدا ـ اجازه میکروفون", audioInitial.copy(showMicrophoneDialog = true)),
        ChallengeQuestionsPreviewScenario("صدا ـ طولانی", audioInitial.copy(recordings = mapOf(8L to audioTake.copy(durationMs = 300000))), toastMessage = UiText.StringResource(R.string.challenge_audio_too_long)),
        ChallengeQuestionsPreviewScenario("صدا ـ خطای پخش", audioInitial.copy(recordings = mapOf(8L to audioTake)), toastMessage = UiText.StringResource(R.string.challenge_audio_play_error)),
        ChallengeQuestionsPreviewScenario("صدا ـ بارگذاری", audioInitial.copy(recordings = mapOf(8L to audioTake), answers = mapOf(8L to file.copy(uri = audioTake.uri.orEmpty(), isRecordedAudio = true, status = AnswerDraft.UploadStatus.Loading, progress = 20)))),
        ChallengeQuestionsPreviewScenario("صدا ـ خطای ارسال، ضبط حفظ شده", audioInitial.copy(recordings = mapOf(8L to audioTake), answers = mapOf(8L to error.copy(uri = audioTake.uri.orEmpty(), isRecordedAudio = true))), toastMessage = UiText.StringResource(R.string.challenge_file_network_error)),
        ChallengeQuestionsPreviewScenario("همه فایل‌ها", initial.copy(questions = listOf(question.copy(fileType = "ALL")))),
    )

    override fun getDisplayName(index: Int) = values.elementAt(index).name
}

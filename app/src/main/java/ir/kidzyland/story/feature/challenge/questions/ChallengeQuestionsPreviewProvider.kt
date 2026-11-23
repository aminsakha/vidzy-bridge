package ir.kidzyland.story.feature.challenge.questions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.toast.ParandeTopToastContent
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.AudioRecording
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.model.formatFileSizeMegabytes

internal data class ChallengeQuestionsPreviewScenario(
    val name: String,
    val state: ChallengeQuestionsContract.State,
    val toastMessage: UiText? = null,
    val toastType: ParandeTopToastType = ParandeTopToastType.Error,
)

internal class ChallengeQuestionsPreviewProvider : PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    private val scenarios = (
        generalQuestionScenarios().withGroup("عمومی") +
        textQuestionScenarios(
            question = ChallengeQuestionUiModel(1, "پرنده چطور به دوستش کمک کرد؟", QuestionType.TEXT_BOX, validator = ChallengeQuestionValidator(maxLength = 45)),
            answer = "پرنده به حرف دوستش گوش کرد.",
        ).withGroup("پاسخ کوتاه") +
        textQuestionScenarios(
            question = ChallengeQuestionUiModel(1, "اگه جای شخصیت قصه بودی، چیکار می‌کردی؟", QuestionType.TEXT_AREA, validator = ChallengeQuestionValidator(maxLength = 500)),
            answer = "اول به حرف دوستم گوش می‌کردم.\nبعد با هم یه راه‌حل پیدا می‌کردیم.",
        ).withGroup("پاسخ بلند") +
        choiceQuestionScenarios(QuestionType.RADIO).withGroup("تک‌انتخابی") +
        choiceQuestionScenarios(QuestionType.CHECK_BOX).withGroup("چندانتخابی") +
        imageChoiceQuestionScenarios().withGroup("انتخاب تصویری") +
        fileQuestionScenarios().withGroup("بارگذاری فایل")
    ).toList()

    override val values = scenarios.asSequence()

    override fun getDisplayName(index: Int): String = scenarios[index].name
}

@Preview(name = "سوال‌های مسابقه", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun ChallengeQuestionsPreview(
    @PreviewParameter(ChallengeQuestionsPreviewProvider::class) scenario: ChallengeQuestionsPreviewScenario,
) {
    ProvideParandeTheme {
        Box(Modifier.fillMaxSize()) {
            ChallengeQuestionsScreen(scenario.state, {})
            scenario.toastMessage?.let {
                ParandeTopToastContent(
                    message = it.asString(),
                    type = scenario.toastType,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp).widthIn(max = 312.dp),
                )
            }
        }
    }
}

private fun Sequence<ChallengeQuestionsPreviewScenario>.withGroup(group: String) =
    map { it.copy(name = "$group · ${it.name}") }

private fun generalQuestionScenarios(): Sequence<ChallengeQuestionsPreviewScenario> {
    val questions = listOf(
        ChallengeQuestionUiModel(1, "او کیست و چه کرد؟", QuestionType.TEXT_BOX, validator = ChallengeQuestionValidator(maxLength = 50)),
        ChallengeQuestionUiModel(2, "اگه جای شخصیت قصه بودی، چیکار می‌کردی؟", QuestionType.TEXT_AREA, validator = ChallengeQuestionValidator(maxLength = 500)),
        ChallengeQuestionUiModel(3, "کدوم بخش قصه رو بیشتر دوست داشتی؟", QuestionType.TEXT_BOX, validator = ChallengeQuestionValidator(maxLength = 45)),
    )
    val content = ChallengeQuestionsContract.State(
        title = "مسابقه قصه‌گویی",
        questions = questions,
        isQuestionsLoading = false,
    )

    return sequenceOf(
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
}

private fun textQuestionScenarios(question: ChallengeQuestionUiModel, answer: String): Sequence<ChallengeQuestionsPreviewScenario> {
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

private fun choiceQuestionScenarios(
    type: QuestionType
): Sequence<ChallengeQuestionsPreviewScenario> {
    val titles =
        listOf(
            "به دوستش کمک کرد",
            "با دوستانش مشورت کرد",
            "تنهایی به سفر رفت",
            "راه خانه را پیدا کرد",
            "یک دوست تازه پیدا کرد",
            "از دیگران کمک خواست",
        )
    val questions =
        (1L..3L).map { id ->
            ChallengeQuestionUiModel(
                id = id,
                title =
                    if (type == QuestionType.RADIO) "پرنده برای پیدا کردن راه خانه چه کار کرد؟"
                    else "پرنده چه کارهای خوبی انجام داد؟",
                type = type,
                options =
                    titles.mapIndexed { index, title ->
                        QuestionOption(index + 101L, id, title, type.name, index)
                    },
            )
        }
    val state = ChallengeQuestionsContract.State(title = "مسابقه قصه‌گویی", questions = questions)
    val selected = state.copy(answers = mapOf(1L to AnswerDraft.Choice(setOf(101L))))
    return sequenceOf(
        ChallengeQuestionsPreviewScenario("بدون انتخاب", state),
        ChallengeQuestionsPreviewScenario("یک انتخاب", selected),
        ChallengeQuestionsPreviewScenario(
            "انتخاب با تصویر سوال",
            selected.copy(
                questions = questions.map { it.copy(imageUrl = "https://example.com/question.jpg") }
            ),
        ),
        ChallengeQuestionsPreviewScenario(
            "انتخاب الزامی",
            state.copy(
                answers = mapOf(1L to AnswerDraft.Choice(emptySet())),
                validationError = UiText.StringResource(R.string.challenge_questions_required),
            ),
        ),
        ChallengeQuestionsPreviewScenario(
            "سوال میانی ـ انتخاب حفظ‌شده",
            selected.copy(
                currentQuestionIndex = 1,
                answers = selected.answers + (2L to AnswerDraft.Choice(setOf(102L))),
            ),
        ),
        ChallengeQuestionsPreviewScenario(
            "آخرین سوال ـ بدون ارسال",
            selected.copy(
                currentQuestionIndex = 2,
                answers = selected.answers + (3L to AnswerDraft.Choice(setOf(103L))),
            ),
        ),
        ChallengeQuestionsPreviewScenario("یک سوال", selected.copy(questions = questions.take(1))),
        ChallengeQuestionsPreviewScenario(
            "عنوان طولانی",
            selected.copy(
                questions =
                    questions.map { question ->
                        question.copy(
                            options =
                                question.options.map {
                                    it.copy(
                                        title =
                                            "پرنده با کمک دوستان مهربانش راه درست خانه را پیدا کرد و به خانه برگشت"
                                    )
                                }
                        )
                    }
            ),
        ),
        ChallengeQuestionsPreviewScenario("تأیید خروج", selected.copy(showExitConfirmation = true)),
    ) +
        if (type == QuestionType.CHECK_BOX)
            sequenceOf(
                ChallengeQuestionsPreviewScenario(
                    "چند انتخاب",
                    state.copy(answers = mapOf(1L to AnswerDraft.Choice(setOf(101L, 103L)))),
                ),
                ChallengeQuestionsPreviewScenario(
                    "همه انتخاب‌ها ـ بدون سقف چهار گزینه",
                    state.copy(
                        answers =
                            mapOf(
                                1L to
                                    AnswerDraft.Choice(
                                        questions.first().options.map { it.id }.toSet()
                                    )
                            )
                    ),
                ),
            )
        else emptySequence()
}

private fun imageChoiceQuestionScenarios(): Sequence<ChallengeQuestionsPreviewScenario> {
    val scenarios =
        choiceQuestionScenarios(QuestionType.IMAGE_CHOICE)
            .map { scenario ->
                scenario.copy(
                    state =
                        scenario.state.copy(
                            questions =
                                scenario.state.questions.map { question ->
                                    question.copy(
                                        options =
                                            question.options.map { option ->
                                                option.copy(
                                                    imageUrl =
                                                        "https://example.com/image-${option.id}.jpg"
                                                )
                                            }
                                    )
                                }
                        )
                )
            }
            .toList()
    return scenarios.asSequence() +
            sequenceOf(
                scenarios.first().let { scenario ->
                    scenario.copy(
                        name = "تعداد فرد گزینه‌ها",
                        state =
                            scenario.state.copy(
                                questions =
                                    scenario.state.questions.map {
                                        it.copy(options = it.options.take(3))
                                    }
                            ),
                    )
                },
                scenarios.first().let { scenario ->
                    scenario.copy(
                        name = "همه تصاویر انتخاب‌شده",
                        state =
                            scenario.state.copy(
                                answers =
                                    mapOf(
                                        1L to
                                            AnswerDraft.Choice(
                                                scenario.state.questions
                                                    .first()
                                                    .options
                                                    .map { it.id }
                                                    .toSet()
                                            )
                                    )
                            ),
                    )
                },
                scenarios.first().let { scenario ->
                    scenario.copy(
                        name = "تصویر ناموجود ـ تلاش مجدد مستقل",
                        state =
                            scenario.state.copy(
                                questions =
                                    scenario.state.questions.map { question ->
                                        question.copy(
                                            options =
                                                question.options.map { it.copy(imageUrl = null) }
                                        )
                                    }
                            ),
                    )
                },
            )
}

private fun fileQuestionScenarios(): Sequence<ChallengeQuestionsPreviewScenario> {
    val question = ChallengeQuestionUiModel(
        id = 8,
        title = "نقاشی قشنگی که کشیدی رو برامون بفرست.",
        type = QuestionType.FILE,
        fileType = "IMAGE",
        maxFileSizeBytes = 15L * 1024 * 1024,
    )
    val initial = ChallengeQuestionsContract.State(title = "مسابقه قصه‌گویی", questions = listOf(question))
    val file = AnswerDraft.File(uri = "content://preview/file", name = "نام فایل")
    val uploaded = initial.copy(answers = mapOf(8L to file.copy(hash = "uploaded-hash", status = AnswerDraft.UploadStatus.Success)))
    val error = file.copy(status = AnswerDraft.UploadStatus.Error)

    val audioInitial = initial.copy(questions = listOf(question.copy(fileType = "MEDIA", title = "قصه‌ای که شنیدی رو با صدای قشنگ خودت برامون بفرست.")))
    val audioTake = AudioRecording(phase = AudioRecording.Phase.Review, uri = "file:///preview/voice.m4a", durationMs = 147000, amplitudes = List(48) { ((it * 17 % 31) + 2) / 33f })

    return sequenceOf(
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
}

package ir.kidzyland.story.feature.challenge.questions.preview.scenario

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel

internal fun choiceQuestionScenarios(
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

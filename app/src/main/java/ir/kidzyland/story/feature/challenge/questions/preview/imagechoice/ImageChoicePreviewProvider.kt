package ir.kidzyland.story.feature.challenge.questions.preview.imagechoice

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.choiceQuestionScenarios

internal class ImageChoicePreviewProvider :
    PreviewParameterProvider<ChallengeQuestionsPreviewScenario> {
    private val scenarios =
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
    override val values =
        scenarios.asSequence() +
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

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}

package ir.kidzyland.story.feature.challenge.questions.model

sealed interface AnswerDraft {
    data class Text(val value: String) : AnswerDraft
}

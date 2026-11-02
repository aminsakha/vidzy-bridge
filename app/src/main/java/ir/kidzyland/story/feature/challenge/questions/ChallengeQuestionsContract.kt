package ir.kidzyland.story.feature.challenge.questions

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel

object ChallengeQuestionsContract {
    data class State(
        val title: String = "",
        val questions: List<ChallengeQuestionUiModel> = emptyList(),
        val currentQuestionIndex: Int = 0,
        val answers: Map<Long, AnswerDraft> = emptyMap(),
        val isQuestionsLoading: Boolean = false,
        val errorMessage: UiText? = null,
        val unavailableMessage: UiText? = null,
        val validationError: UiText? = null,
        val showExitConfirmation: Boolean = false,
        val showSubmitConfirmation: Boolean = false,
        val isSubmitting: Boolean = false,
        val submissionError: UiText? = null,
    ) {
        val currentQuestion: ChallengeQuestionUiModel?
            get() = questions.getOrNull(currentQuestionIndex)

        private val isCurrentQuestionAnswered: Boolean
            get() = when (val answer = answers[currentQuestion?.id]) {
                is AnswerDraft.Text -> answer.value.isNotBlank()
                is AnswerDraft.Choice -> answer.optionIds.isNotEmpty()
                is AnswerDraft.File -> !answer.hash.isNullOrBlank()
                null -> false
            }

        val canGoNext: Boolean
            get() = !isQuestionsLoading && !isSubmitting && currentQuestionIndex < questions.lastIndex &&
                    isCurrentQuestionAnswered && validationError == null

        val canSubmit: Boolean
            get() = !isQuestionsLoading && !isSubmitting && currentQuestionIndex == questions.lastIndex &&
                    isCurrentQuestionAnswered && validationError == null

    }

    sealed interface Action {
        data class OptionClicked(val questionId: Long, val optionId: Long) : Action

        data class TextChanged(val questionId: Long, val value: String) : Action

        data class NextClicked(val questionId: Long) : Action

        data class PreviousClicked(val questionId: Long) : Action

        data class UploadClicked(val questionId: Long) : Action

        data class FileSelected(val questionId: Long, val uri: String) : Action

        data class FileRetryClicked(val questionId: Long) : Action

        data class FileCancelled(val questionId: Long) : Action

        data class FileRemoved(val questionId: Long) : Action

        data object SubmitClicked : Action

        data object SubmitConfirmed : Action

        data object SubmitDismissed : Action

        data object RetryClicked : Action

        data object BackClicked : Action

        data object ExitConfirmed : Action

        data object ExitDismissed : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data class PickFile(val questionId: Long, val mimeTypes: List<String>) : Effect

        data class ShowMessage(val message: UiText, val isError: Boolean = false) : Effect
    }
}

package ir.kidzyland.story.feature.challenge.questions

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel

internal class ChallengeAnswersStateStore(private val savedStateHandle: SavedStateHandle) {
    fun save(challengeId: Long, state: ChallengeQuestionsContract.State) {
        savedStateHandle["answers"] = Bundle().apply {
            putLong("challengeId", challengeId)
            state.currentQuestion?.id?.let { putLong("questionId", it) }
            state.answers.forEach { (id, draft) ->
                if (draft is AnswerDraft.File && draft.isRecordedAudio) return@forEach
                val question = state.questions.firstOrNull { it.id == id } ?: return@forEach
                putBundle(id.toString(), Bundle().apply {
                    putString("type", question.type.name)
                    when (draft) {
                        is AnswerDraft.Text -> putString("value", draft.value)
                        is AnswerDraft.Choice -> putLongArray("options", draft.optionIds.toLongArray())
                        is AnswerDraft.File -> {
                            putString("uri", draft.uri)
                            putString("name", draft.name)
                            putString("hash", draft.hash)
                        }
                    }
                })
            }
        }
    }

    fun read(challengeId: Long, questions: List<ChallengeQuestionUiModel>): Snapshot? {
        val saved = savedStateHandle.get<Bundle>("answers")
            ?.takeIf { it.getLong("challengeId") == challengeId } ?: return null
        val answers = questions.mapNotNull { question ->
            val answer = saved.getBundle(question.id.toString())
            if (answer?.getString("type") != question.type.name) return@mapNotNull null
            val draft = when (question.type) {
                QuestionType.TEXT_BOX, QuestionType.TEXT_AREA ->
                    answer.getString("value")?.let(AnswerDraft::Text)
                QuestionType.RADIO, QuestionType.CHECK_BOX, QuestionType.IMAGE_CHOICE ->
                    AnswerDraft.Choice(answer.getLongArray("options")?.toSet().orEmpty())
                QuestionType.FILE -> answer.getString("uri")?.let { uri ->
                    val hash = answer.getString("hash")
                    AnswerDraft.File(
                        uri = uri,
                        name = answer.getString("name").orEmpty(),
                        hash = hash,
                        status = if (hash.isNullOrBlank()) AnswerDraft.UploadStatus.Cancelled else AnswerDraft.UploadStatus.Success,
                    )
                }
                else -> null
            }
            draft?.let { question.id to it }
        }.toMap()
        return Snapshot(saved.getLong("questionId"), answers)
    }

    fun clear() {
        savedStateHandle.remove<Bundle>("answers")
    }

    data class Snapshot(val questionId: Long, val answers: Map<Long, AnswerDraft>)
}

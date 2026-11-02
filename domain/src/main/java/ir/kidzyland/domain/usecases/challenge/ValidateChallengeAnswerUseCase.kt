package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.domain.models.challenge.QuestionType
import javax.inject.Inject

class ValidateChallengeAnswerUseCase @Inject constructor() {
    operator fun invoke(
        type: QuestionType,
        value: String = "",
        validator: ChallengeQuestionValidator? = null,
        selectedOptionIds: Set<Long> = emptySet(),
        options: List<QuestionOption> = emptyList(),
        fileHash: String? = null,
    ): Error? =
        when (type) {
            QuestionType.TEXT_BOX,
            QuestionType.TEXT_AREA -> {
                val maximum = validator?.maxLength ?: 0
                val minimum = validator?.minLength ?: 0
                val regex = validator?.regex?.takeIf(String::isNotBlank)
                when {
                    value.isBlank() -> Error.Empty
                    value.length < minimum -> Error.NotEnough
                    value.length > maximum -> Error.WrongFormat
                    regex != null &&
                        !runCatching { Regex(regex).matches(value) }.getOrDefault(false) ->
                        Error.WrongFormat
                    else -> null
                }
            }
            QuestionType.RADIO,
            QuestionType.CHECK_BOX,
            QuestionType.IMAGE_CHOICE ->
                when {
                    selectedOptionIds.isEmpty() -> Error.Empty
                    type == QuestionType.RADIO && selectedOptionIds.size != 1 -> Error.WrongFormat
                    selectedOptionIds.any { id -> options.none { it.id == id } } ->
                        Error.WrongFormat
                    else -> null
                }
            QuestionType.FILE -> if (fileHash.isNullOrBlank()) Error.Empty else null
            else -> Error.WrongFormat
        }
}

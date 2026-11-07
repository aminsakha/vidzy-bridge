package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.textfield.ParandeTextField
import ir.kidzyland.core.ui.components.textfield.ParandeTextFieldType
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel

@Composable
internal fun ChallengeTextAnswer(
    question: ChallengeQuestionUiModel,
    value: String,
    error: UiText?,
    onValueChange: (String) -> Unit,
) {
    val counter = "${value.length}/${question.maxLength}".map {
        if (it in '0'..'9') '۰' + (it - '0') else it
    }.joinToString("")
    ParandeTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(R.string.challenge_questions_write),
        helperText = error?.asString() ?: counter,
        isError = error != null,
        type = ParandeTextFieldType.Answer,
        singleLine = question.type == QuestionType.TEXT_BOX,
        modifier = Modifier.fillMaxWidth(),
    )
}

package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.challenge.QuestionOption

@Composable
internal fun ChallengeChoiceAnswer(
    options: List<QuestionOption>,
    selectedIds: Set<Long>,
    multiple: Boolean,
    error: UiText?,
    onOptionClick: (Long) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().animateContentSize(tween(200)).condition(!multiple) { selectableGroup() },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            key(option.id) {
                val isSelected = option.id in selectedIds
                ParandeButton(
                    text = option.title,
                    onClick = { onOptionClick(option.id) },
                    style =
                        if (isSelected) ParandeButtonStyle.Filled else ParandeButtonStyle.Outline,
                    color = ParandeButtonColor.Tertiary,
                    animateColors = true,
                    modifier =
                        Modifier.fillMaxWidth().semantics {
                            role = if (multiple) Role.Checkbox else Role.RadioButton
                            if (multiple) toggleableState = ToggleableState(isSelected)
                            else selected = isSelected
                        },
                )
            }
        }
        error?.let {
            Text(
                it.asString(),
                color = ParandeTheme.colors.error,
                style = ParandeTheme.typography.bodySmall,
            )
        }
    }
}
